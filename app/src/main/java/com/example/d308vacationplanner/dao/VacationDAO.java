package com.example.d308vacationplanner.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.d308vacationplanner.entities.Excursion;
import com.example.d308vacationplanner.entities.Vacation;

import java.util.List;

@Dao
public interface VacationDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void Insert(Vacation vacation);

    @Update
    void Update(Vacation vacation);

    @Delete
    void Delete(Vacation vacation);

    @Query("SELECT * FROM vacations ORDER BY startDate ASC")
    LiveData<List<Vacation>> getAllVacations();

    @Query("SELECT * FROM vacations WHERE vacationId=:vacation;")
    LiveData<Vacation> getVacationById(int vacation);

    @Query("SELECT * FROM excursions WHERE vacationId = :vacationId ORDER BY date")
    LiveData<List<Excursion>> getExcursionsForVacation(int vacationId);

}
