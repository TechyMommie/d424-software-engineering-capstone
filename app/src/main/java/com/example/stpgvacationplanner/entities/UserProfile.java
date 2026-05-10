package com.example.stpgvacationplanner.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_profile")
public class UserProfile
{
    @PrimaryKey
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String imageUri;

    public UserProfile(int userId, String firstName, String lastName, String email, String phone, String imageUri){
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.imageUri = imageUri;
    }

    ///*** Getters ***
    public int getUserId(){
        return userId;
    }
    public String getEmail(){
        return email;
    }
    public String getPhone(){
        return phone;
    }
    public String getImageUri(){
        return imageUri;
    }
    public String getFirstName(){
        return firstName;
    }
    public String getLastName(){
        return lastName;
    }


    ///*** Setters ***
    public void setUserId(int userId){
        this.userId = userId;
    }

}
