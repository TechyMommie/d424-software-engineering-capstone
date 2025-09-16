package com.example.d308vacationplanner.UI;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Date;

import com.example.d308vacationplanner.DateFmt;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;

public class Detail_Excursion extends AppCompatActivity {
    private TextView title,date;
    private Repository repository;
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
            title.setText(e.getExcursionTitle());
            date.setText(DateFmt.format(e.getDate()));
        });

    }

//    public Detail_Excursion(String title, String date) {
//        this.title = title;
//        this.date = date;
//    }

}
