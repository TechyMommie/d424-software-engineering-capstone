package com.example.d308vacationplanner.Notifications;

import android.Manifest;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.UI.Detail_Vacation;

public class VacationAlarmReceiver extends BroadcastReceiver {
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_NOTIFICATION_ID = "notificationId";

    @Override
    public void onReceive(Context context, Intent intent){
        String title = intent.getStringExtra(EXTRA_TITLE);
        String message = intent.getStringExtra(EXTRA_MESSAGE);
        int notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, (int)System.currentTimeMillis());

        String notificationTitle;
        String notificationText;

        if(title == null)title = "Reminder";
        if(message == null) message = "";

        if("VACATION_START".equals(message))
        {
            notificationTitle = "Vacation starting";
            notificationText = title + " is starting today.";
        }
            else if("VACATION_END".equals(message))
            {
                notificationTitle = "Vacation ending";
                notificationText = title + " is ending today.";
            }
                else//Excursion
                {
                    notificationTitle = "Excursion today";
                    notificationText  = title + " is scheduled for today.";
                }

        PendingIntent contentPI = PendingIntent.getActivity(
                context, notificationId, new Intent(context, com.example.d308vacationplanner.UI.Detail_Vacation.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

//        Intent open = new Intent(context, Detail_Vacation.class);
//        PendingIntent contentPI = PendingIntent.getActivity(
//                context,
//                notificationId,
//                open,
//                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
//        );

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(context, App.CH_VACATIONS)
                .setSmallIcon(R.drawable.ic_stat_name)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(contentPI)
                .setAutoCancel(true);
                //.setPriority(NotificationCompat.PRIORITY_DEFAULT);

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        NotificationManagerCompat.from(context).notify(notificationId, notificationBuilder.build());

    }

}
