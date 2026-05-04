package com.example.stpgvacationplanner.UI;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

import android.widget.EditText;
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
    private EditText txtSearchVacations;
    private LiveData<List<Vacation>> currentVacationSource;
    private List<Vacation> allUserVacations = new ArrayList<>();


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

        txtCountdownTitle = findViewById(R.id.txtCountdownTitle);
        txtCountdownDays = findViewById(R.id.txtCountdownDays);
        txtSearchVacations = findViewById(R.id.txtSearchVacations);

        recyclerView = findViewById(R.id.VacationViewExcursionRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vacationAdapter = new  Adapter_Vacation(new ArrayList<>());
        vacationAdapter.setClickListener(this);
        recyclerView.setAdapter(vacationAdapter);

        //loadVacationsForUser();
        loadVacations();
        loadVacationCountdown();

        txtSearchVacations.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterVacations(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        FloatingActionButton fab = findViewById(R.id.AddFAB);
        fab.setOnClickListener(v->{
            Intent i = new Intent(Vacation_View.this, Edit_Vacation.class);
            i.putExtra("USER_ID", currentUserId);
            i.putExtra(EXTRA_MODE, MODE_ADD);
            startActivity(i);
        });
    }

    private void loadVacations() {
        repository.getVacationsByUserId(currentUserId).observe(this, vacations -> {
            if (vacations == null) {
                allUserVacations = new ArrayList<>();
            } else {
                allUserVacations = vacations;
            }

            Log.d("VACATION_TEST", "Loaded vacations: " + allUserVacations.size());

            filterVacations(txtSearchVacations.getText().toString());
        });
    }

    private void filterVacations(String searchText) {
        if (allUserVacations == null) {
            allUserVacations = new ArrayList<>();
        }

        String search = searchText == null ? "" : searchText.trim().toLowerCase();

        Log.d("VACATION_TEST", "Searching: " + search);
        Log.d("VACATION_TEST", "Available vacations: " + allUserVacations.size());

        if (search.isEmpty()) {
            Log.d("VACATION_TEST", "Empty search, showing all: " + allUserVacations.size());
            vacationAdapter.setData(allUserVacations);
            return;
        }

        List<Vacation> filteredList = new ArrayList<>();

        Log.d("VACATION_TEST", "Filtered vacations: " + filteredList.size());
        vacationAdapter.setData(filteredList);

        for (Vacation vacation : allUserVacations) {
            String title = vacation.getVacationTitle() == null ? "" : vacation.getVacationTitle().toLowerCase();
            String hotel = vacation.getHotelName() == null ? "" : vacation.getHotelName().toLowerCase();
            String start = vacation.getStartDate() == null ? "" : vacation.getStartDate().toLowerCase();
            String end = vacation.getEndDate() == null ? "" : vacation.getEndDate().toLowerCase();

            if (title.contains(search)
                    || hotel.contains(search)
                    || start.contains(search)
                    || end.contains(search)) {
                filteredList.add(vacation);
            }
        }

        Log.d("VACATION_TEST", "Filtered vacations: " + filteredList.size());
        vacationAdapter.setData(filteredList);
    }

//    private void loadVacations() {
//        repository.getVacationsByUserId(currentUserId).observe(this, vacations -> {
//            if (vacations == null) {
//                allUserVacations = new ArrayList<>();
//            } else {
//                allUserVacations = vacations;
//            }
//
//            filterVacations(txtSearchVacations.getText().toString());
//        });
//    }
//
//    private void filterVacations(String searchText) {
//        String search = searchText == null ? "" : searchText.trim().toLowerCase();
//
//        if (search.isEmpty()) {
//            vacationAdapter.setData(allUserVacations);
//            return;
//        }
//
//        List<Vacation> filteredList = new ArrayList<>();
//
//        for (Vacation vacation : allUserVacations) {
//            if (vacation.getVacationTitle().toLowerCase().contains(search)
//                    || vacation.getHotelName().toLowerCase().contains(search)
//                    || vacation.getStartDate().toLowerCase().contains(search)
//                    || vacation.getEndDate().toLowerCase().contains(search)) {
//                filteredList.add(vacation);
//            }
//        }
//
//        vacationAdapter.setData(filteredList);
//    }
//    private void loadVacations(String searchText) {
//        if (currentVacationSource != null) {
//            currentVacationSource.removeObservers(this);
//        }
//
//        if (searchText == null || searchText.trim().isEmpty()) {
//            currentVacationSource = repository.getVacationsByUserId(currentUserId);
//        } else {
//            currentVacationSource = repository.searchVacationsByUserId(currentUserId, searchText.trim());
//        }
//
//        currentVacationSource.observe(this, vacations -> {
//            if (vacations == null) {
//                vacationAdapter.setData(new ArrayList<>());
//                return;
//            }
//
//            vacationAdapter.setData(vacations);
//
//            if (vacations.isEmpty() && searchText != null && !searchText.trim().isEmpty()) {
//                Toast.makeText(this, "No vacations found", Toast.LENGTH_SHORT).show();
//            }
//        });
//    }

//    private void loadVacationsForUser(){
//        repository.getVacationsByUserId(currentUserId).observe(this, vacations -> {
//            vacationAdapter.setData(vacations);
//        });
   // }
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
//
//    @Override
//    protected void onResume(){
//        super.onResume();
//
//        if (currentUserId != -1 && vacationAdapter != null) {
////            loadVacations(txtSearchVacations.getText().toString());
//            loadVacationCountdown();
//        }
//    }
    @Override
    protected void onResume() {
        super.onResume();
        loadVacationCountdown();
    }
}
