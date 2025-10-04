package com.example.d308vacationplanner.UI;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.Log;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.d308vacationplanner.DateFmt;
//import com.example.d308vacationplanner.Manifest;
import com.example.d308vacationplanner.Notifications.AlarmHelper;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;
import com.example.d308vacationplanner.entities.Vacation;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.Executors;



public class Edit_Vacation extends AppCompatActivity {
    private EditText txtTitle, txtHotel, txtStart, txtEnd;
    private SwitchCompat swAlertStart, swAlertEnd;
    private Repository repository;
    private int pendingVacationId;
    private String pendingTitle;
    private Date pendingStart, pendingEnd;
    private boolean isPendingStartEnabled, isPendingEndEnabled;


    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    schedulePendingAlertIfExist();
                }
            });

    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            schedulePendingAlertIfExist();
        }
    }

    private void schedulePendingAlertIfExist(){
        if(isPendingStartEnabled)
            AlarmHelper.scheduleVacationStart(this,pendingVacationId, pendingTitle, pendingStart);
        if(isPendingEndEnabled)
            AlarmHelper.scheduleVacationEnd(this, pendingVacationId,pendingTitle, pendingEnd);
    }


//
//    private  void openNoticationSetting(){
//        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
//                .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
//        startActivity(intent);
//    }

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        Log.d("Edit", "Edit_Vacation onCreate()");
        setContentView(R.layout.activity_vacation_detail_edit);
        ensureNotificationPermission();

        //**********************************************************************************************Test
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED){
        ActivityCompat.requestPermissions(
            this,
            new String[]{Manifest.permission.POST_NOTIFICATIONS},
            1
    );
      //**********************************************************************************************Test
    }
}

        repository = new Repository(getApplication());

        //int excursionId = getIntent().getIntExtra(Detail_Excursion.EXTRA_EXCURSION_ID, -1);//ASN
        int vacationId = getIntent().getIntExtra(Detail_Vacation.EXTRA_VACATION_ID, -1);
        TextView header = findViewById(R.id.vacationedit_title);

        if (vacationId == -1) {
            // New excursion
            setTitle("New Vacation");
            header.setText("New Vacation");
        } else {
            // Editing existing excursion
            setTitle("Edit Vacation");
            header.setText("Edit Vacation");
        }

        //Bind text editors.
        txtTitle = findViewById(R.id.title_edittext);
        txtHotel = findViewById(R.id.hotel_editext);
        txtStart = findViewById(R.id.start_editext);
        txtEnd = findViewById(R.id.end_editext);
        swAlertStart = findViewById(R.id.swAlertStart);
        swAlertEnd = findViewById(R.id.swAlertEnd);


        attachDatePicker(txtStart);
        attachDatePicker(txtEnd);

        //If a vacation exist, load the data.
        if(vacationId != -1)
        {
            repository.getVacation(vacationId).observe(this, v->{
                if(v == null)return;
                //Bind data to text editors
                txtTitle.setText(v.getVacationTitle());
                txtHotel.setText(v.getHotelName());
                txtStart.setText(v.getStartDate());
                txtEnd.setText(v.getEndDate());
            });

            //Set save button click for edited vacations.
            findViewById(R.id.btnSaveVacation).setOnClickListener(v->{
                String title = txtTitle.getText().toString().trim();
                String hotel = txtHotel.getText().toString().trim();
                Date start = DateFmt.parseStrict(txtStart.getText().toString());
                Date end = DateFmt.parseStrict(txtEnd.getText().toString());

                if (start == null) { txtStart.setError("Use " + DateFmt.PATTERN); return; }
                if (end == null)   { txtEnd.setError("Use " + DateFmt.PATTERN); return; }
                if (!end.after(start)) { txtEnd.setError("End date must be AFTER start date"); return; }

                //Save data changes to row in vacation table.
                repository.getVacation(vacationId).observe(this,va->{
                    if(va == null)return;
                    va.setVacationTitle(title);
                    va.setHotelName(hotel);
                    va.setStartDate(DateFmt.format(start));
                    va.setEndDate(DateFmt.format(end));
                    Executors.newSingleThreadExecutor().execute(()->{
                        repository.updateVacation(va);
                        AlarmHelper.scheduleVacationStart(this, vacationId, title, start);
                        AlarmHelper.scheduleVacationEnd(this, vacationId, title, end);
                        runOnUiThread(this::finish);
                    });


                });
            });
            return;
        }
        else{
            //Save data/ insert new row into the vacation table.
            findViewById(R.id.btnSaveVacation).setOnClickListener(e -> {
                String title = txtTitle.getText().toString().trim();
                String hotel = txtHotel.getText().toString().trim();
                Date start = DateFmt.parseStrict(txtStart.getText().toString());
                Date end = DateFmt.parseStrict(txtEnd.getText().toString());
                boolean alertStart = swAlertStart.isChecked();
                boolean alertEnd = swAlertEnd.isChecked();

                if (start == null) { txtStart.setError("Use " + DateFmt.PATTERN); return; }
                if (end == null)   { txtEnd.setError("Use " + DateFmt.PATTERN); return; }
                //if valid then save
                if(validateVacationDates(start, end)){
                    Vacation v = new Vacation(
                            title,
                            0,
                            hotel,
                            DateFmt.format(start),
                            DateFmt.format(end)
                    );
                    repository.insertVacation(v);
                    finish();
                }

                pendingVacationId   = vacationId;
                pendingTitle        = title;
                pendingStart        = start;
                pendingEnd          = end;
                isPendingStartEnabled = swAlertStart.isChecked();
                isPendingEndEnabled   = swAlertEnd.isChecked();

                ensureNotificationPermission();



                //runOnUiThread(()-> ensureNotificationPermission());

                if(alertStart){
                    AlarmHelper.scheduleVacationStart(Edit_Vacation.this, vacationId, title, start);
                }
                if(alertEnd){
                    AlarmHelper.scheduleVacationStart(Edit_Vacation.this, vacationId, title, end);
                }

            });
        }

        //Cancel edits.
        findViewById(R.id.btnCancel).setOnClickListener(v->{
            setResult(RESULT_CANCELED);
            finish();
        });

    }

    private void attachDatePicker(EditText field) {
        field.setInputType(InputType.TYPE_NULL);
        field.setFocusable(false);
        field.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            Date existing = DateFmt.parseStrict(field.getText().toString()); // keep parse in DateFmt
            if (existing != null) cal.setTime(existing);

            int y = cal.get(Calendar.YEAR), m = cal.get(Calendar.MONTH), d = cal.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {
                        Calendar c = Calendar.getInstance();
                        c.set(year, month, day, 0, 0, 0);
                        field.setText(DateFmt.format(c.getTime())); // keep format in DateFmt
                    },
                    y, m, d
            ).show();
        });
    }

    private boolean validateVacationDates(Date start, Date end){
        if(start == null || end == null){
            Toast.makeText(this, "Please select both a start and end date.", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(!end.after(start)){
            Toast.makeText(this,"End date must be after start date.", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }
}
