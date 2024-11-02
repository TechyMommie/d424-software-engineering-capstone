package com.example.d308vacationplanner;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Vacation_View extends AppCompatActivity  implements VacationItemClickListener{
    RecyclerView recyclerView;
    List<Item_Vacation> itemList;
    Adapter_Vacation vacationAdapter;

    //Test Code
    Date d1 = new Date(2025, 11, 21);
    Date d3 = new Date(2025, 12, 3);

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacations);
        recyclerView = findViewById(R.id.recyclerView);
        itemList = new ArrayList<>();

        //Test Code
        Item_Vacation item1 = new Item_Vacation("Item1","Hotel1",d1,d3);
        Item_Vacation item2 = new Item_Vacation("Item2","Hotel2",d1,d3);
        Item_Vacation item3 = new Item_Vacation("Item3","Hotel3",d1,d3);

        itemList.add(item1);
        itemList.add(item2);
        itemList.add(item3);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        vacationAdapter = new Adapter_Vacation(itemList);
        recyclerView.setAdapter(vacationAdapter);

        vacationAdapter.setClickListener(this);
    }

    @Override
    public void onClick(View v, int pos) {
        //Add code to display new view
    }
}
