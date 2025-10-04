package com.example.d308vacationplanner.Notifications;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

public class App extends Application {

    public static final String CH_VACATIONS = "vacations";

    @Override
    public void onCreate(){
        super.onCreate();
//        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
//            NotificationChannel ch = new NotificationChannel(
//                    CH_VACATIONS,
//                    "Vacation & Excursion Alerts",
//                    NotificationManager.IMPORTANCE_DEFAULT
//            );
//            ch.setDescription("Alerts for vacation start/end and excursions");
//            getSystemService(NotificationManager.class).createNotificationChannel(ch);
//        }


        //Test****************************
        if(Build.VERSION.SDK_INT >= 26){
            var ch = new NotificationChannel("vacations", "Vacation Alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.enableVibration(true);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }
}
