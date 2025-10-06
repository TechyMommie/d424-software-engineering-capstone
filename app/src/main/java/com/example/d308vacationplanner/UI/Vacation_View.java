package com.example.d308vacationplanner.UI;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.Adapter_Vacation;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.VacationItemClickListener;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import kotlin.OverloadResolutionByLambdaReturnType;

public class Vacation_View extends AppCompatActivity  implements VacationItemClickListener {
    RecyclerView recyclerView;
    LiveData<List<Vacation>> itemVacationList;
    Adapter_Vacation vacationAdapter;
    private Repository repository;
    public static final String EXTRA_MODE = "MODE";
    public static final String MODE_ADD = "ADD";


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        Log.d("NAV","Detail_Vacation onCreate()");
        setContentView(R.layout.activity_vacations);

        recyclerView = findViewById(R.id.VacationViewExcursionRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vacationAdapter = new  Adapter_Vacation(new ArrayList<>());
        vacationAdapter.setClickListener(this);

        recyclerView.setAdapter(vacationAdapter);
        repository = new Repository(getApplication());



        itemVacationList = repository.getmAllVacations();
        //Fills the vacation table if no data exists
//        if(vacationAdapter.getItemCount() < 1)
//            repository.fillVacationIfEmpty();
        repository.getmAllVacations().observe(this,vacation -> {
            if(vacation == null)return;
            vacationAdapter.setData(vacation);
        });

        FloatingActionButton fab = findViewById(R.id.AddFAB);
        fab.setOnClickListener(v->{
            Intent i = new Intent(Vacation_View.this, Edit_Vacation.class);
            i.putExtra(EXTRA_MODE, MODE_ADD);
            startActivity(i);
        });

    }

    //Open Detail Vacation View
    @Override
    public void onClick(View v, int pos) {
        Vacation clicked = vacationAdapter.getItem(pos);
        Intent i = new Intent(Vacation_View.this, Detail_Vacation.class);
        i.putExtra(Detail_Vacation.EXTRA_VACATION_ID, clicked.getVacationId());
        startActivity(i);
    }

    @Override
    protected void onResume(){
        //Refresh list when returning.
        super.onResume();
    }
}
