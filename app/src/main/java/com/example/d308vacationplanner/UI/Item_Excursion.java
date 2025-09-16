package com.example.d308vacationplanner.UI;

import java.util.Date;

public class Item_Excursion{
    int excursionId;
    String title;
    Date date;
    int vacationId;

    public Item_Excursion(String title, Date date, int vacationId){
        this.title = title;
        this.date = date;
        this.vacationId = vacationId;
    }

    //Get
    public Date getDate() {
        return date;
    }
    public String getTitle() {
        return title;
    }

    //Set
    public void setDate(Date date) {
        this.date = date;
    }
    public void setTitle(String title) {
        this.title = title;
    }

}
