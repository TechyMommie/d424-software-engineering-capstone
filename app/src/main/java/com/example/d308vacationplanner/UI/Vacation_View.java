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

import java.util.ArrayList;
import java.util.List;

public class Vacation_View extends AppCompatActivity  implements VacationItemClickListener {
    RecyclerView recyclerView;
    LiveData<List<Vacation>> itemVacationList;
    Adapter_Vacation vacationAdapter;
    private Repository repository;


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
        repository.fillVacationIfEmpty();

        itemVacationList = repository.getmAllVacations();
        repository.getmAllVacations().observe(this,vacation -> {
            if(vacation == null)return;
            vacationAdapter.setData(vacation);
        });

    }

    @Override
    public void onClick(View v, int pos) {
        Vacation clicked = vacationAdapter.getItem(pos);
        Intent i = new Intent(Vacation_View.this, Detail_Vacation.class);
        i.putExtra(Detail_Vacation.EXTRA_VACATION_ID, clicked.getVacationId());
        startActivity(i);
    }
}
