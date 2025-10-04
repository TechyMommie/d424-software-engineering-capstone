package com.example.d308vacationplanner.entities;

import androidx.lifecycle.LiveData;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import com.example.d308vacationplanner.dao.ExcursionDAO;

@Entity(tableName = "excursions",
foreignKeys = @ForeignKey(
        entity = Vacation.class,
        parentColumns = "vacationId",
        childColumns = "vacationId",
        onDelete = ForeignKey.NO_ACTION
    ),
    indices = {@Index("vacationId")}
)
public class Excursion {
    @PrimaryKey(autoGenerate = true)
    private int excursionId;
    private String excursionTitle;
    private String date;

    private int vacationId;

    public Excursion(int excursionId, String excursionTitle, String date, int vacationId) {
        this.excursionId = excursionId;
        this.excursionTitle = excursionTitle;
        this.date = date;
        this.vacationId = vacationId;
    }

    public int getVacationId() {
        return vacationId;
    }

    public void setVacationId(int vacationId) {
        this.vacationId = vacationId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getExcursionTitle() {
        return excursionTitle;
    }

    public void setExcursionTitle(String excursionName) {
        this.excursionTitle = excursionName;
    }

    public int getExcursionId() {
        return excursionId;
    }

    public void setExcursionId(int excursionID) {
        this.excursionId = excursionID;
    }
}
