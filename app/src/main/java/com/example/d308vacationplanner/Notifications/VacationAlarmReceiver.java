package com.example.d308vacationplanner.Notifications;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.d308vacationplanner.R;


public class VacationAlarmReceiver extends BroadcastReceiver {
    @SuppressLint("MissingPermission")
    @Override public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        int vacationId = intent.getIntExtra("vacationId", -1);
        String title = intent.getStringExtra("title");

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    "vacations", "Vacation Alerts", NotificationManager.IMPORTANCE_HIGH);
            context.getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }

        String content = "Vacation: " + (title == null ? "(no title)" : title);
        if ("VACATION_START".equals(action)) content += " starts today!";
        if ("VACATION_END".equals(action))   content += " ends today.";

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(context, "vacations")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Vacation reminder")
                .setContentText(content)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        // use different notify ids so both can appear
        int notifyId = "VACATION_START".equals(action) ? (300000 + vacationId) : (310000 + vacationId);
        NotificationManagerCompat.from(context).notify(notifyId, notificationBuilder.build());
    }
}
