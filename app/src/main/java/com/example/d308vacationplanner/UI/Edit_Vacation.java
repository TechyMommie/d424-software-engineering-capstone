package com.example.d308vacationplanner.UI;

import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;
import com.example.d308vacationplanner.entities.Vacation;

public class Edit_Vacation extends AppCompatActivity {
    private EditText txtTitle, txtHotel, txtStart, txtEnd;

    private Repository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        Log.d("Edit", "Edit_Vacation onCreate()");
        setContentView(R.layout.activity_vacation_detail_edit);

        repository = new Repository(getApplication());

        //int excursionId = getIntent().getIntExtra(Detail_Excursion.EXTRA_EXCURSION_ID, -1);
        int vacationId = getIntent().getIntExtra(Detail_Vacation.EXTRA_VACATION_ID, -1);

        txtTitle = findViewById(R.id.title_edittext);
        txtHotel = findViewById(R.id.hotel_editext);
        txtStart = findViewById(R.id.start_editext);
        txtEnd = findViewById(R.id.end_editext);

        if(vacationId != -1)
        {
            repository.getVacation(vacationId).observe(this, v->{
                if(v == null)return;
                txtTitle.setText(v.getVacationTitle());
                txtHotel.setText(v.getHotelName());
                txtStart.setText(v.getStartDate());
                txtEnd.setText(v.getEndDate());
            });

            //Set save button click for edited vacations.
            findViewById(R.id.btnSaveVacation).setOnClickListener(v->{
                String title = txtTitle.getText().toString().trim();
                String hotel = txtHotel.getText().toString().trim();
                String start = txtStart.getText().toString().trim();
                String end = txtEnd.getText().toString().trim();

                repository.getVacation(vacationId).observe(this,va->{
                    if(v == null)return;
                    va.setVacationTitle(title);
                    va.setHotelName(hotel);
                    va.setStartDate(start);
                    va.setEndDate(end);
                    repository.updateVacation(va);
                    finish();
                });
            });
            return;
        }
        else{
            findViewById(R.id.btnSaveVacation).setOnClickListener(e -> {
                String title = txtTitle.getText().toString().trim();
                String hotel = txtHotel.getText().toString().trim();
                String start = txtStart.getText().toString().trim();
                String end = txtEnd.getText().toString().trim();

                Vacation v = new Vacation(
                        title,
                        0,
                        hotel,
                        start,
                        end
                );
                repository.insertVacation(v);
                finish();
            });
        }

        findViewById(R.id.btnCancel).setOnClickListener(v->{
            setResult(RESULT_CANCELED);
            finish();
        });

    }

}
