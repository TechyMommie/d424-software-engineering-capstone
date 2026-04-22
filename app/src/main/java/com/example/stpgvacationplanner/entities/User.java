package com.example.stpgvacationplanner.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    private int userId;
    private String username;
    public String password;

//*** Getters ***
    public int getUserId() {
        return userId;
    }
    public String getUsername(){
        return username;
    }
    public String getPassword() {
        return password;
    }

//*** Setters ***
    public void setUserId(int userId) {
        this.userId = userId;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public void setPassword(String password){
        this.password = password;
    }


}
