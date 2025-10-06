// AlarmHelper.java
package com.example.d308vacationplanner.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Date;

public final class AlarmHelper {
    private AlarmHelper() {}
    private static int rcExcursion(int excursionId)     { return 100000 + excursionId; }
    private static int rcVacationStart(int vacationId)  { return 200000 + vacationId; }
    private static int rcVacationEnd(int vacationId)    { return 210000 + vacationId; }


    private static boolean dueNow(long whenMillis){
        long now = System.currentTimeMillis();
        return whenMillis <= now + 1500L;
    }


    /// ****** Excursions *******
    public static void scheduleExcursion(Context context, int excursionId, String title, Date when) {
        if (excursionId <= 0 || when == null)
            return;
        long time = when.getTime();
        if(dueNow(time)){
            fireExcursionNow(context, excursionId, title);
            return;
        }

        if (!canScheduleExact(context))
            return;

        Intent intent = new Intent(context, ExcursionAlarmReceiver.class)
                .setAction("EXCURSION_ALERT")
                .putExtra("excursionId", excursionId)
                .putExtra("title", title);

        PendingIntent pIntent = PendingIntent.getBroadcast(
                context,
                rcExcursion(excursionId),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        scheduleExact(context, when.getTime(), pIntent);
    }

    public static void cancelExcursion(Context ctx, int excursionId) {
        Intent i = new Intent(ctx, ExcursionAlarmReceiver.class).setAction("EXCURSION_ALERT");
        PendingIntent pi = PendingIntent.getBroadcast(
                ctx, rcExcursion(excursionId), i,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );
        if (pi != null) {
            AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
            am.cancel(pi);
            pi.cancel();
        }
    }

    private static void fireExcursionNow(Context context, int excursionId, String title){
        Intent i = new Intent(context, ExcursionAlarmReceiver.class)
                .setAction("EXCURSION_ALERT")
                .putExtra("excursionId", excursionId)
                .putExtra("title", title);
        context.sendBroadcast(i);
    }

    /// ****** End Excursion ******

    /// ****** Vacations *******
    public static void scheduleVacationStart(Context context, int vacationId, String title, Date when) {
        if(vacationId <= 0 || when == null)
            return;
        long time = when.getTime();
        if(dueNow(time)){
            fireVacationNow(context, vacationId, title, true);
            return;
        }

        if(!canScheduleExact(context))
            return;

        scheduleVacation(context, vacationId, title, when, true);
    }

    public static void scheduleVacationEnd(Context context, int vacationId, String title, Date when) {
        if(vacationId <= 0 || when == null)
            return;
        long time = when.getTime();
        if(dueNow(time)){
            fireVacationNow(context, vacationId, title, false);
            return;
        }
        if(!canScheduleExact(context))
            return;
        scheduleVacation(context, vacationId, title, when, false);
    }

    public static void cancelVacationStart(Context context, int vacationId) {
        cancelVacation(context, vacationId, true);
    }
    public static void cancelVacationEnd(Context context, int vacationId) {
        cancelVacation(context, vacationId, false);
    }

    private static void scheduleVacation(Context context, int vacationId, String title, Date when, boolean isStart) {
        if (vacationId <= 0 || when == null) return;
        if (!canScheduleExact(context)) return;

        String action = isStart ? "VACATION_START" : "VACATION_END";
        int rc = isStart ? rcVacationStart(vacationId) : rcVacationEnd(vacationId);

        Intent intent = new Intent(context, VacationAlarmReceiver.class)
                .setAction(action)
                .putExtra("vacationId", vacationId)
                .putExtra("title", title);

        PendingIntent pIntent = PendingIntent.getBroadcast(
                context,
                rc,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        scheduleExact(context, when.getTime(), pIntent);
    }

    private static void cancelVacation(Context context, int vacationId, boolean start) {
        String action = start ? "VACATION_START" : "VACATION_END";
        int rc = start ? rcVacationStart(vacationId) : rcVacationEnd(vacationId);

        Intent i = new Intent(context, VacationAlarmReceiver.class).setAction(action);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, rc, i,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );
        if (pi != null) {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            am.cancel(pi);
            pi.cancel();
        }
    }

    private static boolean canScheduleExact(Context context) {
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            return am.canScheduleExactAlarms();
        }
        return true;
    }

    private static void scheduleExact(Context context, long triggerAtMillis, PendingIntent pi) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (Build.VERSION.SDK_INT >= 23) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
        } else {
            am.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
        }
    }

    private static void fireVacationNow(Context context, int vacationId, String title, boolean isStart){
        String action = isStart ? "VACATION_START" : "VACATION_END";
        Intent i = new Intent(context, VacationAlarmReceiver.class)
                .setAction(action)
                .putExtra("vacationId", vacationId)
                .putExtra("title",title);
        context.sendBroadcast(i);
    }
    /// ****** End Vacations *******
}
