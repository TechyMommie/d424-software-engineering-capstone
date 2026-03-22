package com.example.stpgvacationplanner.notifications;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

public class App extends Application {


    @Override
    public void onCreate(){
        super.onCreate();

        if(Build.VERSION.SDK_INT >= 26){
            var ch = new NotificationChannel("vacations", "Vacation Alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.enableVibration(true);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }
}
