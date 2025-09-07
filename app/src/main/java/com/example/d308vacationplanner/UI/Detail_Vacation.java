package com.example.d308vacationplanner.UI;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.Adapter_Excursion;
import com.example.d308vacationplanner.Adapter_Vacation;
import com.example.d308vacationplanner.ExcursionItemClickListener;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.ViewModel.VacationViewModel;
import com.example.d308vacationplanner.database.Repository;

import java.util.ArrayList;
import java.util.List;

public class Detail_Vacation extends AppCompatActivity implements ExcursionItemClickListener {
    RecyclerView recyclerView;
    List<Item_Excursion> itemExcursionList;
    Adapter_Excursion excursionAdapter;
    Adapter_Vacation vacationAdapter;
//    int VacationId;
//    int ExcursionId;
//    String title,hotel;
//    Date startdate,endDate;
//    EditText titleEdit;
//    Item_Vacation item;
//    Date d1 = new Date(2025, 11, 21);
//    Date d3 = new Date(2025, 12, 3);

    private Repository repository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_detail);

        int vacationId = getIntent().getIntExtra("vacationId", -1);
        if(vacationId == -1){
            finish();// no id passed; bail or show error
            return;
        }

        recyclerView = findViewById(R.id.VacationViewRecyclerView);
        itemExcursionList = new ArrayList<>();

        VacationViewModel vm = new ViewModelProvider(this).get(VacationViewModel.class);

//        //TestCode
//        Item_Excursion item1 = new Item_Excursion("Boat Ride",d1);
//        Item_Excursion item2 = new Item_Excursion("Diving",d1);
//        Item_Excursion item3 = new Item_Excursion("Bus Ride",d3);
//
//        itemExcursionList.add(item1);
//        itemExcursionList.add(item2);
//        itemExcursionList.add(item3);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        excursionAdapter = new Adapter_Excursion(itemExcursionList);
        recyclerView.setAdapter(excursionAdapter);

        excursionAdapter.setClickListener(this);
    }

    @Override
    public void onClick(View v, int pos) {
        repository = new Repository(getApplication());
        //List<Item_Excursion> allExcursions = repository.getmAllExcursions();
        //final Adapter_Excursion adapterExcursion = new Adapter_Excursion(allExcursions);
    }

    public void enterExcursions(View v){
        Intent intent = new Intent(Detail_Vacation.this,Detail_Excursion.class);
        startActivity(intent);
    }
}
