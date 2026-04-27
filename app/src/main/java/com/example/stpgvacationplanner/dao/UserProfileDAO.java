package com.example.stpgvacationplanner.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.stpgvacationplanner.entities.UserProfile;

@Dao
public interface UserProfileDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertProfile(UserProfile profile);

    @Update
    void updateProfile(UserProfile profile);

    @Query("SELECT * FROM user_profile WHERE userId = :userId LIMIT 1")
    UserProfile getProfileByUserId(int userId);

    @Query("DELETE FROM user_profile WHERE userId = :userId")
    void deleteProfile(int userId);

}
