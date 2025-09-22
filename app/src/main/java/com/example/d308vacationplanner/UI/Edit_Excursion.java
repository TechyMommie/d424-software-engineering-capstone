package com.example.d308vacationplanner.UI;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;

public class Edit_Excursion extends AppCompatActivity {
    private EditText txtTitle,txtDate;
    private Repository repository;
    private int excursionId;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        Log.d("Edit","Edit_Excursion onCreate()");
        setContentView(R.layout.activity_excursion_detail_edit);

        repository = new Repository(getApplication());

        int excursionId = getIntent().getIntExtra(Detail_Excursion.EXTRA_EXCURSION_ID, -1);
        int vacationId = getIntent().getIntExtra(Detail_Vacation.EXTRA_VACATION_ID, -1);

        txtTitle = findViewById(R.id.title_edittext);
        txtDate = findViewById(R.id.date_editext);

        //excursionId = getIntent().getIntExtra(Detail_Excursion.EXTRA_EXCURSION_ID, -1);
        if(excursionId != -1){
             repository.getExcursion(excursionId).observe(this,e->{
                 if(e== null)return;
                 txtTitle.setText(e.getExcursionTitle());
                 txtDate.setText(e.getDate());
             });
            //Set save button click to set new values.
            findViewById(R.id.btnSaveExcursion).setOnClickListener(v->{
                String title = txtTitle.getText().toString().trim();
                String date = txtDate.getText().toString().trim();

                repository.getExcursion(excursionId).observe(this, e->{
                    if(e == null) return;
                    e.setExcursionTitle(title);
                    e.setDate(date);
                    repository.updateExcursion(e);
                    finish();
                });
            });
            //finish();
            return;
        }
        else if (vacationId != -1){
            findViewById(R.id.btnSaveExcursion).setOnClickListener(v ->{
                String title = txtTitle.getText().toString().trim();
                String date = txtDate.getText().toString().trim();

                Excursion e = new Excursion(
                        0,
                        title,
                        date,
                        vacationId
                );
                repository.insertExcursion(e);
                finish();
            });
        }
        else{
            Toast.makeText(this, "Missing Ids", Toast.LENGTH_SHORT).show();
            finish();
        }

        //Sets cancel button and returns to previous screen.
        findViewById(R.id.btnCancelExcursion).setOnClickListener(v->{
            setResult(RESULT_CANCELED);
            finish();
        });

    }

}
