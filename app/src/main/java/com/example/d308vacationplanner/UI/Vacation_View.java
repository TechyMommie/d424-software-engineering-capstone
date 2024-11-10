package com.example.d308vacationplanner.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.Adapter_Vacation;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.VacationItemClickListener;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Vacation;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Vacation_View extends AppCompatActivity  implements VacationItemClickListener {
    RecyclerView recyclerView;
    List<Item_Vacation> itemVacationList;
    Adapter_Vacation vacationAdapter;

    //Test Code
    Date d1 = new Date(2025, 11, 21);
    Date d3 = new Date(2025, 12, 3);
    private Repository repository;


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacations);
        recyclerView = findViewById(R.id.recyclerView);
        itemVacationList = new ArrayList<>();

        //Test Code
        Item_Vacation item1 = new Item_Vacation("Item1","Hotel1",d1,d3);
        Item_Vacation item2 = new Item_Vacation("Item2","Hotel2",d1,d3);
        Item_Vacation item3 = new Item_Vacation("Item3","Hotel3",d1,d3);

        itemVacationList.add(item1);
        itemVacationList.add(item2);
        itemVacationList.add(item3);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        vacationAdapter = new Adapter_Vacation(itemVacationList);
        recyclerView.setAdapter(vacationAdapter);

        vacationAdapter.setClickListener(this);

    }

    @Override
    public void onClick(View v, int pos) {
        repository=new Repository(getApplication());
        Vacation vacation = new Vacation("Item1",1,"Hotel1",d1.toString(),d3.toString());
        repository.insert(vacation);
        //Open associated item's detail view
        Intent intent = new Intent(Vacation_View.this, Detail_Vacation.class);
        startActivity(intent);
    }
}
