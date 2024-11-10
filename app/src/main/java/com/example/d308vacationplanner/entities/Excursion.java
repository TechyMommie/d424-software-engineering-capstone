package com.example.d308vacationplanner.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "excursions")
public class Excursion{
    @PrimaryKey(autoGenerate = true)
    private int excursionID;
    private String excursionTitle;
    private Long date;

    private int vacationID;

    public Excursion(int excursionID, String excursionTitle, Long date, int vacationID) {
        this.excursionID = excursionID;
        this.excursionTitle = excursionTitle;
        this.date = date;
        this.vacationID = vacationID;
    }

    public int getVacationID() {
        return vacationID;
    }

    public void setVacationID(int vacationID) {
        this.vacationID = vacationID;
    }

    public Long getDate() {
        return date;
    }

    public void setDate(Long date) {
        this.date = date;
    }

    public String getExcursionTitle() {
        return excursionTitle;
    }

    public void setExcursionTitle(String excursionName) {
        this.excursionTitle = excursionName;
    }

    public int getExcursionID() {
        return excursionID;
    }

    public void setExcursionID(int excursionID) {
        this.excursionID = excursionID;
    }
}
