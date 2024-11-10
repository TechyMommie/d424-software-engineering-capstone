package com.example.d308vacationplanner.UI;

import java.util.Date;

public class Detail_Excursion {
    String title;
    Date date;

    public Detail_Excursion(String title, Date date) {
        this.title = title;
        this.date = date;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
