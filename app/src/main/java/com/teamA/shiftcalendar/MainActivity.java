package com.teamA.shiftcalendar;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.webkit.*;
import android.widget.Toast;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
    WebView web;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new AlarmBridge(), "AndroidAlarm");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        createChannel();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 20);
    }
    void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel("team_a_alarms","Team A alarms",NotificationManager.IMPORTANCE_HIGH);
            c.setDescription("Working-day shift alarms");
            c.enableVibration(true);
            c.setSound(android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI,
                new android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_ALARM).build());
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
    }
    class AlarmBridge {
        @JavascriptInterface public void syncAlarms(String json) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    try {
                        JSONArray arr = new JSONArray(json);
                        AlarmScheduler.sync(MainActivity.this, arr);
                        if (Build.VERSION.SDK_INT >= 31 && !getSystemService(AlarmManager.class).canScheduleExactAlarms()) {
                            Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.parse("package:" + getPackageName()));
                            try { startActivity(i); } catch(Exception ignored) {}
                            Toast.makeText(MainActivity.this,"Please allow exact alarms for reliable working-day alerts.",Toast.LENGTH_LONG).show();
                        }
                    } catch(Exception e) {
                        Toast.makeText(MainActivity.this,"Could not update alarms.",Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
