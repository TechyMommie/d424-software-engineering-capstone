package com.example.d308vacationplanner.UI;

import java.util.Date;

public class Item_Vacation {
    int id;
    String title,hotel;
    Date startDate, endDate;

    public Item_Vacation(String title, String hotel, Date startDate, Date endDate){
        this.title = title;
        this.hotel = hotel;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    //Get
    public String getTitle() {return title;}
    public int getId() {return id;}
    public String getHotel() {
        return hotel;
    }
    public Date getStartDate() {
        return startDate;
    }
    public Date getEndDate() {
        return endDate;
    }

    //Set
    public void setTitle(String title) {this.title = title;}
    public void setHotel(String hotel) {
        this.hotel = hotel;
    }
    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }
    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
}
