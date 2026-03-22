package com.example.stpgvacationplanner.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.stpgvacationplanner.entities.Excursion;

import java.util.List;

@Dao
public interface ExcursionDAO {

    @Query("SELECT COUNT(*) FROM excursions WHERE vacationId = :vacationId")
    int countByVacation(long vacationId);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void Insert(Excursion excursion);

    @Update
    void Update(Excursion excursion);

    @Delete
    void Delete(Excursion excursion);

    @Query("SELECT * FROM excursions ORDER BY date ASC")
    LiveData<List<Excursion>> getAllExcursions();

    @Query("SELECT * FROM excursions WHERE excursionID=:excursionId;")
    LiveData<Excursion> getExcursionById(int excursionId);

    @Query("SELECT * FROM excursions WHERE vacationId=:vacation ORDER BY date ASC;")
    LiveData<List<Excursion>> getAssociatedExcursions(int vacation);
}
