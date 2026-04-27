package com.example.stpgvacationplanner.UI;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.stpgvacationplanner.adapters.Adapter_Vacation;
import com.example.stpgvacationplanner.R;
import com.example.stpgvacationplanner.VacationItemClickListener;
import com.example.stpgvacationplanner.database.Repository;
import com.example.stpgvacationplanner.entities.Vacation;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class Vacation_View extends AppCompatActivity  implements VacationItemClickListener {
    RecyclerView recyclerView;
    LiveData<List<Vacation>> itemVacationList;
    Adapter_Vacation vacationAdapter;
    private Repository repository;
    public static final String EXTRA_MODE = "MODE";
    public static final String MODE_ADD = "ADD";
    private TextView txtCountdownTitle;
    private TextView txtCountdownDays;
    private int currentUserId;


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        Log.d("NAV","Detail_Vacation onCreate()");
        setContentView(R.layout.activity_vacations);

        repository = new Repository(getApplication());
        currentUserId = getIntent().getIntExtra("USER_ID", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "User ID was not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ///ToolBar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.getMenu().clear();
        toolbar.inflateMenu(R.menu.menu_user_profile_only);

        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.action_profile) {
                Intent intent = new Intent(Vacation_View.this, User_Profile.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            }

            return false;
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        currentUserId = getIntent().getIntExtra("USER_ID", -1);
        txtCountdownTitle = findViewById(R.id.txtCountdownTitle);
        txtCountdownDays = findViewById(R.id.txtCountdownDays);

        loadVacationCountdown();

        recyclerView = findViewById(R.id.VacationViewExcursionRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vacationAdapter = new  Adapter_Vacation(new ArrayList<>());
        vacationAdapter.setClickListener(this);

        recyclerView.setAdapter(vacationAdapter);
        repository = new Repository(getApplication());

        //itemVacationList = repository.getmAllVacations();
        itemVacationList = repository.getVacationsByUserId(currentUserId);
        repository.getVacationsByUserId(currentUserId).observe(this, vacation -> {
            if(vacation == null)return;
            vacationAdapter.setData(vacation);
        });

//        repository.getmAllVacations().observe(this,vacation -> {
//            if(vacation == null)return;
//            vacationAdapter.setData(vacation);
//        });

        FloatingActionButton fab = findViewById(R.id.AddFAB);
        fab.setOnClickListener(v->{
            Intent i = new Intent(Vacation_View.this, Edit_Vacation.class);
            i.putExtra("USER_ID", currentUserId);
            i.putExtra(EXTRA_MODE, MODE_ADD);
            startActivity(i);
        });

    }

    private void loadVacationCountdown() {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
        String today = sdf.format(new Date());

        //repository.getClosestUpcomingVacation(today).observe(this, vacation -> {
        repository.getClosestUpcomingVacationByUserId(currentUserId, today).observe(this, vacation -> {
            if (vacation == null) {
                txtCountdownTitle.setText("No Upcoming Vacation");
                txtCountdownDays.setText("Add a vacation to see your countdown.");
                return;
            }

            try {
                Date todayDate = sdf.parse(today);
                Date startDate = sdf.parse(vacation.getStartDate());

                long diff = startDate.getTime() - todayDate.getTime();
                long daysRemaining = TimeUnit.MILLISECONDS.toDays(diff);

                txtCountdownTitle.setText(vacation.getVacationTitle());

                if (daysRemaining == 0) {
                    txtCountdownDays.setText("Your vacation starts today!");
                } else if (daysRemaining == 1) {
                    txtCountdownDays.setText("1 day until your vacation!");
                } else {
                    txtCountdownDays.setText(daysRemaining + " days until your vacation!");
                }

            } catch (Exception e) {
                txtCountdownTitle.setText("Countdown Error");
                txtCountdownDays.setText("Could not calculate vacation countdown.");
            }
        });
    }

    ///Open Detail Vacation View
    @Override
    public void onClick(View v, int pos) {
        Vacation clicked = vacationAdapter.getItem(pos);
        Intent i = new Intent(Vacation_View.this, Detail_Vacation.class);
        i.putExtra("USER_ID", currentUserId);
        i.putExtra(Detail_Vacation.EXTRA_VACATION_ID, clicked.getVacationId());
        startActivity(i);
    }

    @Override
    protected void onResume(){
        //Refreshes list when returning.
        super.onResume();
    }
}
