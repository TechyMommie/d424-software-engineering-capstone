package com.example.d308vacationplanner.UI;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.Adapter_Excursion;
import com.example.d308vacationplanner.Adapter_Vacation;
import com.example.d308vacationplanner.DateFmt;
import com.example.d308vacationplanner.ExcursionItemClickListener;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;
import com.example.d308vacationplanner.entities.Vacation;

import java.util.ArrayList;
import java.util.List;

public class Detail_Vacation extends AppCompatActivity implements ExcursionItemClickListener {
    RecyclerView recyclerView;
    Repository repository;
    private Vacation currentVacation;
    LiveData<List<Excursion>> itemExcursionList;
    Adapter_Excursion excursionAdapter;
    Adapter_Vacation vacationAdapter;
    private TextView txtTitle, txtHotel, txtStart,txtEnd;
    public static final String EXTRA_VACATION_ID =
            "com.example.d308vacationplanner.vacationId";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_detail);

        int vacationId = getIntent().getIntExtra(EXTRA_VACATION_ID, -1);
        if (vacationId == -1) {
            Toast.makeText(this, "Missing vacation id", Toast.LENGTH_SHORT).show();//Remove
            finish();
            return;
        }

        txtTitle = findViewById(R.id.title_txt);
        txtHotel = findViewById(R.id.hotel_txt);
        txtStart = findViewById(R.id.start_txt);
        txtEnd = findViewById(R.id.end_txt);

        recyclerView = findViewById(R.id.VacationViewExcursionRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        excursionAdapter = new Adapter_Excursion(new ArrayList<>());
        excursionAdapter.setClickListener(this);
        recyclerView.setAdapter(excursionAdapter);

        repository = new Repository(getApplication());

        repository.getVacation(vacationId).observe(this, v-> {
            if(v == null) return;
            currentVacation = v;
            txtTitle.setText(v.getVacationTitle());
            txtHotel.setText(v.getHotelName());
            txtStart.setText(DateFmt.format(v.getStartDate()));
            txtEnd.setText(DateFmt.format(v.getEndDate()));
        });

        repository.getAssociatedExcursions(vacationId).observe(this,excursions -> {
            if(excursions == null)return;
            excursionAdapter.setData(excursions);
        });

        findViewById(R.id.btnVacationEdit).setOnClickListener(v->{
            Intent i = new Intent(Detail_Vacation.this, Edit_Vacation.class);
            i.putExtra(Detail_Vacation.EXTRA_VACATION_ID, vacationId);
            startActivity(i);
        });

        findViewById(R.id.btnVacationDelete).setOnClickListener(v->{
            new AlertDialog.Builder(this)
                    .setTitle("Are you sure you want to delete this Vacation?")
                    .setMessage("This can not be undone.")
                    .setPositiveButton("Delete",(d,w)->{
                        if(currentVacation != null){
                            repository.deleteVacation(currentVacation);
                            Toast.makeText(this, "Vacation deleted.",Toast.LENGTH_SHORT).show();
                            finish();
                        }
                        else{
                            Toast.makeText(this,"Nothing to delete.",Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel",null)
                    .show();
        });;

        findViewById(R.id.btnAddExcursion).setOnClickListener(v->{
            Intent i = new Intent(Detail_Vacation.this,Edit_Excursion.class);
            i.putExtra(Detail_Vacation.EXTRA_VACATION_ID, vacationId);
            startActivity(i);
        });
    }


    @Override
    public void onClick(View v, int pos) {
        Excursion clicked = excursionAdapter.getItem(pos);
        Intent i = new Intent(Detail_Vacation.this, Detail_Excursion.class);
        i.putExtra(Detail_Excursion.EXTRA_EXCURSION_ID, clicked.getExcursionId());
        startActivity(i);
    }

    public void enterExcursions(View v){
        Intent intent = new Intent(Detail_Vacation.this,Detail_Excursion.class);
        startActivity(intent);
    }
}
