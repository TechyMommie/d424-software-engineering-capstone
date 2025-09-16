package com.example.d308vacationplanner.UI;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.Adapter_Excursion;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.entities.Excursion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Excursion_View extends AppCompatActivity{

    RecyclerView recyclerView;
    List<Excursion> itemExcursionList;
    Adapter_Excursion excursionAdapter;

    //Test Code
//    Date d1 = new Date(2025, 11, 21);
//    Date d3 = new Date(2025, 12, 3);

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursions);
        recyclerView = findViewById(R.id.VacationViewExcursionRecyclerView);
        itemExcursionList = new ArrayList<>();

//        Item_Excursion item1 = new Item_Excursion("Underwater",d1);
//        Item_Excursion item2 = new Item_Excursion("Boat Trip",d3);
//        Item_Excursion item3 = new Item_Excursion("Swim wth the fish",d1);

//        itemExcursionList.add(item1);
//        itemExcursionList.add(item2);
//        itemExcursionList.add(item3);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        excursionAdapter = new Adapter_Excursion(itemExcursionList);
        recyclerView.setAdapter(excursionAdapter);


    }
}
