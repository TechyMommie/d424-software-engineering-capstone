package com.example.d308vacationplanner.Notifications;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.example.d308vacationplanner.R;

public class ExcursionAlarmReceiver extends BroadcastReceiver {
    @SuppressLint("MissingPermission")
    @Override public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("title");
        int id = intent.getIntExtra("excursionId", -1);

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    "vacations", "Vacation Alerts", NotificationManager.IMPORTANCE_HIGH);
            context.getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(context, "vacations")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Excursion reminder")
                .setContentText((title == null ? "Excursion" : title) + " is today.")
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        // Unique notify id so multiple can show
        int notifyId = 400000 + Math.max(0, id);
        NotificationManagerCompat.from(context).notify(notifyId, notificationBuilder.build());
    }
}
