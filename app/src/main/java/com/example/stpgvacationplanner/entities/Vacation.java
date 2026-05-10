package com.example.stpgvacationplanner.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "vacations")
public class Vacation {
    @PrimaryKey(autoGenerate = true)
    private int vacationId;
    private String vacationTitle;
    private String hotelName;
    private String startDate;
    private String endDate;
    private int userId;

    public Vacation(String vacationTitle, int vacationId, String hotelName, String startDate, String endDate) {
        this.vacationId = vacationId;
        this.vacationTitle = vacationTitle;
        this.hotelName = hotelName;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    ///*** Getters ***
    public int getUserId(){return userId;}
    public int getVacationId() {
        return vacationId;
    }
    public String getStartDate() {
        return startDate;
    }
    public String getHotelName() {
        return hotelName;
    }
    public String getEndDate() {
        return endDate;
    }
    public String getVacationTitle() {
        return vacationTitle;
    }


    ///*** Setters ***
    public void setUserId(int userId){this.userId = userId;}
    public void setVacationId(int vacationId) {
        this.vacationId = vacationId;
    }
    public void setVacationTitle(String vacationTitle) {
        this.vacationTitle = vacationTitle;
    }

    public void setHotelName(String hotelName) {
        this.hotelName = hotelName;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}
