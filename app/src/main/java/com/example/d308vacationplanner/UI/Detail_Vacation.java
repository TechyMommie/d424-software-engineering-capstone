package com.example.d308vacationplanner.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.Adapter_Excursion;
import com.example.d308vacationplanner.ExcursionItemClickListener;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Detail_Vacation extends AppCompatActivity implements ExcursionItemClickListener {
    RecyclerView recyclerView;
    List<Item_Excursion> itemExcursionList;
    Adapter_Excursion excursionAdapter;
    String title,hotel;
    Date startdate,endDate;
    EditText titleEdit;
    Item_Vacation item;
    Date d1 = new Date(2025, 11, 21);
    Date d3 = new Date(2025, 12, 3);

    private Repository repository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_detail);
         //May need to get the  value from the vacation activity or adapter?
        recyclerView = findViewById(R.id.recyclerView);
        itemExcursionList = new ArrayList<>();

        //TestCode
        Item_Excursion item1 = new Item_Excursion("Boat Ride",d1);
        Item_Excursion item2 = new Item_Excursion("Diving",d1);
        Item_Excursion item3 = new Item_Excursion("Bus Ride",d3);

        itemExcursionList.add(item1);
        itemExcursionList.add(item2);
        itemExcursionList.add(item3);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        excursionAdapter = new Adapter_Excursion(itemExcursionList);
        recyclerView.setAdapter(excursionAdapter);

        excursionAdapter.setClickListener(this);
    }

    @Override
    public void onClick(View v, int pos) {
//        repository = new Repository(getApplication());
//        Excursion excursion = new Excursion();
//        repository.insert(excursion);
//        //Open associated item's detail view
//        Intent intent = new Intent(Detail_Vacation.this,Detail_Excursion.class);
//        startActivity(intent);
    }
}
