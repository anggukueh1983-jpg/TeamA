package com.teamA.shiftcalendar;

import android.app.*;
import android.content.*;
import android.os.Build;
import org.json.*;
import java.util.*;

public class AlarmScheduler {
    static final long DAY=86400000L;
    static final long START= new GregorianCalendar(2024, Calendar.JULY, 1).getTimeInMillis();
    static boolean isWork(Calendar d) {
        Calendar a=(Calendar)d.clone(); a.set(Calendar.HOUR_OF_DAY,0);a.set(Calendar.MINUTE,0);a.set(Calendar.SECOND,0);a.set(Calendar.MILLISECOND,0);
        Calendar st=new GregorianCalendar(2024,Calendar.JULY,1);
        long diff=a.getTimeInMillis()-st.getTimeInMillis();
        long days=diff/DAY;
        if(diff<0 && diff%DAY!=0) days--;
        int x=(int)((days%28+28)%28);
        return (x>=0&&x<=3)||(x>=9&&x<=13)||(x>=18&&x<=22);
    }
    static Calendar nextWorkTime(String hhmm) throws Exception {
        String[] p=hhmm.split(":"); int h=Integer.parseInt(p[0]),m=Integer.parseInt(p[1]);
        Calendar now=Calendar.getInstance(), candidate=Calendar.getInstance();
        candidate.set(Calendar.HOUR_OF_DAY,h);candidate.set(Calendar.MINUTE,m);candidate.set(Calendar.SECOND,0);candidate.set(Calendar.MILLISECOND,0);
        for(int i=0;i<29;i++) {
            if(candidate.after(now) && isWork(candidate)) return candidate;
            candidate.add(Calendar.DATE,1);
        }
        return candidate;
    }
    static void sync(Context c, JSONArray arr) throws Exception {
        c.getSharedPreferences("team_a_native_alarms",0).edit().putString("alarms",arr.toString()).apply();
        AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        for(int i=0;i<arr.length();i++) {
            JSONObject o=arr.getJSONObject(i);
            String id=o.getString("id"),time=o.getString("time"),label=o.optString("label","");
            scheduleOne(c,am,id,time,label);
        }
        // Cancel previously stored alarm IDs no longer present.
        Set<String> keep=new HashSet<>();
        for(int i=0;i<arr.length();i++) keep.add(arr.getJSONObject(i).getString("id"));
        String old=c.getSharedPreferences("team_a_native_alarms",0).getString("ids","");
        if(!old.isEmpty()) for(String id:old.split(",")) if(!keep.contains(id)) cancel(c,am,id);
        String ids="";
        for(String id:keep) ids=(ids.isEmpty()?id:ids+","+id);
        c.getSharedPreferences("team_a_native_alarms",0).edit().putString("ids",ids).apply();
    }
    static void scheduleOne(Context c, AlarmManager am, String id,String time,String label) throws Exception {
        Calendar when=nextWorkTime(time);
        Intent intent=new Intent(c,AlarmReceiver.class);
        intent.putExtra("id",id);intent.putExtra("time",time);intent.putExtra("label",label);
        PendingIntent pi=PendingIntent.getBroadcast(c,id.hashCode(),intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when.getTimeInMillis(),pi);
        } else if(Build.VERSION.SDK_INT>=23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when.getTimeInMillis(),pi);
        else am.setExact(AlarmManager.RTC_WAKEUP,when.getTimeInMillis(),pi);
    }
    static void cancel(Context c,AlarmManager am,String id) {
        Intent i=new Intent(c,AlarmReceiver.class);
        PendingIntent pi=PendingIntent.getBroadcast(c,id.hashCode(),i,PendingIntent.FLAG_NO_CREATE|PendingIntent.FLAG_IMMUTABLE);
        if(pi!=null){am.cancel(pi);pi.cancel();}
    }
}
