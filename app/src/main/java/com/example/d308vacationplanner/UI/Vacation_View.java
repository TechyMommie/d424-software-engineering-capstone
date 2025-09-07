package com.example.d308vacationplanner.UI;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.Adapter_Vacation;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.VacationItemClickListener;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Vacation;

import java.lang.reflect.GenericArrayType;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Vacation_View extends AppCompatActivity  implements VacationItemClickListener {
    RecyclerView recyclerView;
    List<Vacation> itemVacationList;
    Adapter_Vacation vacationAdapter;

    //Test Code
//    Date d1 = new Date(2025, 11, 21);
//    Date d3 = new Date(2025, 12, 3);
    private Repository repository;


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        Log.d("NAV","Detail_Vacation onCreate()");
        setContentView(R.layout.activity_vacations);

        recyclerView = findViewById(R.id.VacationViewRecyclerView);
        //LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vacationAdapter = new  Adapter_Vacation(new ArrayList<>());
        vacationAdapter.setClickListener(this);
        recyclerView.setAdapter(vacationAdapter);

        //recyclerView.setAdapter(vacationAdapter);

        //vacationAdapter.setClickListener(this);
        repository = new Repository(getApplication());
        repository.fillIfEmpty();

        //itemVacationList = repository.getmAllVacations();
        repository.getmAllVacations().observe(this,vacation -> {
            if(vacation == null)return;
            vacationAdapter.setData(vacation);
        });

    }

    @Override
    public void onClick(View v, int pos) {
        repository=new Repository(getApplication());
        Vacation clicked = vacationAdapter.getItem(pos);



        Log.d("NAV","Button clicked");//for testing
        Intent i = new Intent(this, Detail_Vacation.class);


        i.putExtra("vacationId", clicked.getVacationId());
        startActivity(i);
        //recyclerView = findViewById(R.id.recyclerView);
    }
}
