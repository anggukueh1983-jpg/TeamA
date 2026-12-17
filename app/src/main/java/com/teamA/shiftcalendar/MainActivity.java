package com.teamA.shiftcalendar;

import android.app.*;
import android.content.*;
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
    }
    class AlarmBridge {
        @JavascriptInterface public void syncAlarms(String json) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                try {
                    JSONArray arr = new JSONArray(json);
                    AlarmScheduler.sync(MainActivity.this, arr);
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
