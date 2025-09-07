package com.example.d308vacationplanner.UI;

import java.util.Date;

public class Detail_Excursion {
    int excursionId =1;
    String title;
    Date date;

    public Detail_Excursion(String title, Date date) {
        this.title = title;
        this.date = date;
    }

    //Gets
    public int getExcursionId(){return excursionId;}
    public String getTitle() {
        return title;
    }
    public Date getDate() {
        return date;
    }

    //Sets
    public void setTitle(String title) {this.title = title;}
    public void setDate(Date date) {this.date = date;}
}
