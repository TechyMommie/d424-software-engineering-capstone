package com.example.d308vacationplanner.UI;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Date;

import com.example.d308vacationplanner.DateFmt;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;

public class Detail_Excursion extends AppCompatActivity {
    private TextView title,date;
    private Repository repository;
    private Excursion currentExcursion;
    public static final String EXTRA_EXCURSION_ID = "com.example.d308vacationplanner.EXTRA_EXCURSION_ID";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_excursion_detail);

        int excursionId = getIntent().getIntExtra(EXTRA_EXCURSION_ID, -1);
        if(excursionId == -1){
            finish();
            return;
        }

        title = findViewById(R.id.title_txt);
        date = findViewById(R.id.date_txt);

        repository = new Repository(getApplication());

        repository.getExcursion(excursionId).observe(this, e -> {
            if (e == null) return;
            currentExcursion = e;
            title.setText(e.getExcursionTitle());
            date.setText(DateFmt.format(e.getDate()));
        });

        findViewById(R.id.btnExcursionEdit).setOnClickListener(v->{
            Intent i = new Intent(Detail_Excursion.this, Edit_Excursion.class);
            i.putExtra(Detail_Excursion.EXTRA_EXCURSION_ID, excursionId);
            startActivity(i);
        });

        findViewById(R.id.btnExcursionDelete).setOnClickListener(v->{
            new AlertDialog.Builder(this)
                    .setTitle("Are you sure you want to delete this excursion?")
                    .setMessage("This can not be undone.")
                    .setPositiveButton("Delete",(d,w)->{
                        if(currentExcursion != null){
                            repository.deleteExcursion(currentExcursion);
                            Toast.makeText(this, "Excursion deleted.",Toast.LENGTH_SHORT).show();
                            finish();
                          }
                        else{
                            Toast.makeText(this,"Nothing to delete.",Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel",null)
                    .show();
        });

    }

//    public Detail_Excursion(String title, String date) {
//        this.title = title;
//        this.date = date;
//    }

}
