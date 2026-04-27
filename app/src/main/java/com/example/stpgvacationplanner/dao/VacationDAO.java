package com.example.stpgvacationplanner.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.stpgvacationplanner.entities.Excursion;
import com.example.stpgvacationplanner.entities.Vacation;

import java.util.List;

@Dao
public interface VacationDAO {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void Insert(Vacation vacation);

    @Update
    void Update(Vacation vacation);

    @Delete
    void Delete(Vacation vacation);

    @Query("SELECT * FROM vacations WHERE userId = :userId")
    LiveData<List<Vacation>> getVacationsByUserId(int userId);

    @Query("SELECT COUNT(*) FROM vacations WHERE vacationId = :vacationId")
    int countByVacation(long vacationId);

    @Query("SELECT * FROM vacations ORDER BY startDate ASC")
    LiveData<List<Vacation>> getAllVacations();

    @Query("SELECT * FROM vacations WHERE vacationId=:vacation")
    LiveData<Vacation> getVacationById(int vacation);

    @Query("SELECT * FROM excursions WHERE vacationId = :vacationId ORDER BY date")
    LiveData<List<Excursion>> getExcursionsForVacation(int vacationId);

//    @Query("SELECT * FROM vacations " +
//            "WHERE startDate >= :today " +
//            "ORDER BY startDate ASC " +
//            "LIMIT 1")
//    LiveData<Vacation> getClosestUpcomingVacation(String today);
    @Query("SELECT * FROM vacations " +
            "WHERE userId = :userId AND startDate >= :today " +
            "ORDER BY startDate ASC LIMIT 1")
    LiveData<Vacation> getClosestUpcomingVacationByUserId(int userId, String today);

    @Query(" DELETE FROM vacations " +
            "WHERE vacationId = :vacationId " +
            "AND NOT EXISTS (SELECT 1 FROM excursions WHERE vacationId = :vacationId)")
    int deleteIfNoExcursions(long vacationId);

    @Query("SELECT * FROM vacations WHERE vacationId = :id LIMIT 1")
    Vacation getVacationNow(int id);
}
