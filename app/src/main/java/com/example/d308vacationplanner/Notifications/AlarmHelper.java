package com.example.d308vacationplanner.Notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;
import java.util.Date;

public class AlarmHelper {


    private static PendingIntent buildPI(Context ctx, int req, String kind, String itemTitle) {
        Intent i = new Intent(ctx, VacationAlarmReceiver.class)
                .putExtra(VacationAlarmReceiver.EXTRA_MESSAGE,  kind)
                .putExtra(VacationAlarmReceiver.EXTRA_TITLE, itemTitle)
                .putExtra(VacationAlarmReceiver.EXTRA_NOTIFICATION_ID,   req);
        return PendingIntent.getBroadcast(ctx, req, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }


    public static void scheduleVacationStart(Context context, int vacationId, String vacationTitle, Date start) {
        long when = normalizeToNineAM(start.getTime());
        int req   = vacationId * 10 + 1;
        setExact(context, when, buildPI(context, req, "VACATION_START", vacationTitle));
    }

    public static void scheduleVacationEnd(Context context, int vacationId, String vacationTitle, Date end) {
        long when = normalizeToNineAM(end.getTime());
        int req   = vacationId * 10 + 2;
        setExact(context, when, buildPI(context, req, "VACATION_END", vacationTitle));
    }

    public static void scheduleExcursion(Context context, int excursionId, String excursionTitle, Date date) {
        long when = normalizeToNineAM(date.getTime());
        int req   = excursionId * 1000 + 7;
        setExact(context, when, buildPI(context, req, "EXCURSION", excursionTitle));
    }

    private static void setExact(Context context, long whenMillis, PendingIntent pi){
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if(am == null)
            return;

        if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M){
            am.setExact(AlarmManager.RTC_WAKEUP, whenMillis, pi);
        }
        else{
            am.setExact(AlarmManager.RTC_WAKEUP,whenMillis,pi);
        }
    }

    private static long normalizeToNineAM(long millis){
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY,9);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static void cancelVacationStart(Context context, int vacationId){
            int req = vacationId * 10 + 1;
            PendingIntent pi = buildPI(context, req, "", "");
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(pi);
    }

    public static void cancelVacationEnd(Context context, int vacationId){
            int req = vacationId * 10 + 2;
            PendingIntent pi = buildPI(context, req, "", "");
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(pi);
    }

    public static void cancelExcursion(Context context, int excursionId){
            int req = excursionId * 1000 + 7;
            PendingIntent pi = buildPI(context, req, "", "");
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(pi);
    }

}
