package com.example.stpgvacationplanner.UI;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stpgvacationplanner.adapters.Adapter_Excursion;
import com.example.stpgvacationplanner.R;
import com.example.stpgvacationplanner.entities.Excursion;

import java.util.ArrayList;
import java.util.List;

public class Excursion_View extends AppCompatActivity{

    RecyclerView recyclerView;
    List<Excursion> itemExcursionList;
    Adapter_Excursion excursionAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursions);
        recyclerView = findViewById(R.id.VacationViewExcursionRecyclerView);
        itemExcursionList = new ArrayList<>();

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        excursionAdapter = new Adapter_Excursion(itemExcursionList);
        recyclerView.setAdapter(excursionAdapter);


    }
}
