package com.teamA.shiftcalendar;

import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;

public class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String id=intent.getStringExtra("id"), time=intent.getStringExtra("time"), label=intent.getStringExtra("label");
        String message=(label==null||label.trim().isEmpty())?"Team A working-day alarm":label;
        Notification.Builder b = Build.VERSION.SDK_INT>=26 ?
            new Notification.Builder(context,"team_a_alarms") : new Notification.Builder(context);
        b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Team A alarm")
            .setContentText(message).setAutoCancel(true).setCategory(Notification.CATEGORY_ALARM)
            .setPriority(Notification.PRIORITY_MAX).setVibrate(new long[]{0,400,180,500});
        NotificationManager nm=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.notify(id==null?1:id.hashCode(),b.build());
        // Schedule the next occurrence on the next working date in the 28-day rotation.
        try {
            AlarmManager am=(AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
            AlarmScheduler.scheduleOne(context,am,id,time,label);
        } catch(Exception ignored) {}
    }
}
