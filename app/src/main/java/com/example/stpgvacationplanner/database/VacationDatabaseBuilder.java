package com.example.stpgvacationplanner.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.stpgvacationplanner.dao.ExcursionDAO;
import com.example.stpgvacationplanner.dao.UserDAO;
import com.example.stpgvacationplanner.dao.UserProfileDAO;
import com.example.stpgvacationplanner.dao.VacationDAO;
import com.example.stpgvacationplanner.entities.Excursion;
import com.example.stpgvacationplanner.entities.User;
import com.example.stpgvacationplanner.entities.UserProfile;
import com.example.stpgvacationplanner.entities.Vacation;

@Database(entities = {Vacation.class, Excursion.class, User.class, UserProfile.class}, version = 11, exportSchema = false)
public abstract class VacationDatabaseBuilder extends RoomDatabase {
    public abstract VacationDAO vacationDAO();
    public abstract ExcursionDAO excursionDAO();
    public abstract UserDAO userDAO();
    public abstract UserProfileDAO userProfileDAO();
    private static volatile VacationDatabaseBuilder INSTANCE;

    static VacationDatabaseBuilder getDatabase(final Context context){
        if(INSTANCE==null){
            synchronized (VacationDatabaseBuilder.class){
                if(INSTANCE==null){
                    INSTANCE= Room.databaseBuilder(context.getApplicationContext(),VacationDatabaseBuilder.class, "MyVacationDatabase.db")
                            .allowMainThreadQueries()
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

}
