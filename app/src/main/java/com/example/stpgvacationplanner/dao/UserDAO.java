package com.example.stpgvacationplanner.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.stpgvacationplanner.entities.User;
import com.example.stpgvacationplanner.entities.UserProfile;

import java.util.List;

@Dao
public interface UserDAO {
//    @Insert
//    void Insert(User user);
    @Insert
    long Insert(User user);
    @Update
    void Update(User user);
    @Delete
    void Delete(User user);

    @Query("SELECT * FROM users")
    LiveData<List<User>> getAllUsers();

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User login(String username, String password);

//    @Query("SELECT * FROM users WHERE username LIKE '%' || :searchQuery || '%'")
//    List<User> searchUsers(String searchQuery);
//
//    @Query("UPDATE users SET password = :newPassword WHERE userId = :userId")
//    void updatePassword(int userId, String newPassword);
//
//    @Query("UPDATE users SET password = :password WHERE username = :username")
//    void updatePasswordByUsername(String username, String password);

}
