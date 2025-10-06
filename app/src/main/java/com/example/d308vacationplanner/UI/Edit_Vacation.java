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
import android.widget.Toast;
import android.Manifest;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;

import com.example.d308vacationplanner.DateFmt;
import com.example.d308vacationplanner.Notifications.AlarmHelper;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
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
    private Vacation existingVacation;
    private boolean isPendingStartEnabled, isPendingEndEnabled;


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        Log.d("Edit", "Edit_Vacation onCreate()");
        setContentView(R.layout.activity_vacation_detail_edit);
        ensureNotificationPermission();

//        //**********************************************************************************************Test
//        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
//            if (ContextCompat.checkSelfPermission(
//                    this,
//                    Manifest.permission.POST_NOTIFICATIONS
//                    ) != PackageManager.PERMISSION_GRANTED){
//        ActivityCompat.requestPermissions(
//            this,
//            new String[]{Manifest.permission.POST_NOTIFICATIONS},
//            1
//    );
//      //**********************************************************************************************Test
//    }
//}

        repository = new Repository(getApplication());

        int vacationId = getIntent().getIntExtra(Detail_Vacation.EXTRA_VACATION_ID, -1);

        ///Bind text editors.
        txtTitle = findViewById(R.id.title_edittext);
        txtHotel = findViewById(R.id.hotel_editext);
        txtStart = findViewById(R.id.start_editext);
        txtEnd = findViewById(R.id.end_editext);
        swAlertStart = findViewById(R.id.swAlertStart);
        swAlertEnd = findViewById(R.id.swAlertEnd);

        swAlertStart.setOnCheckedChangeListener((btn, isChecked) ->
                Log.d("Edit_Vacation", "swAlertStart toggled: " + isChecked));
        swAlertEnd.setOnCheckedChangeListener((btn, isChecked) ->
                Log.d("Edit_Vacation", "swAlertEnd toggled: " + isChecked));

        attachDatePicker(txtStart);
        attachDatePicker(txtEnd);

        ///If a vacation exist, load the data.
        if(vacationId != -1) {
            setTitle("Edit Vacation");
            repository.getVacation(vacationId).observe(this, v -> {
                if (v == null) return;
                existingVacation = v;

                txtTitle.setText(v.getVacationTitle());
                txtHotel.setText(v.getHotelName());
                txtStart.setText(v.getStartDate());
                txtEnd.setText(v.getEndDate());
            });
            findViewById(R.id.btnSaveVacation).setOnClickListener(v-> saveEditedVacation(vacationId));
        }
        else
        {
          setTitle("New Vacation");
          findViewById(R.id.btnSaveVacation).setOnClickListener(v-> saveNewVacation());
        }

//        if(ensureExactAlarmAllowed()){
//           testVacationEndIn10s();
//        }

        ///Cancel edits.
        findViewById(R.id.btnCancel).setOnClickListener(v->{
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    ///Attaches date picker to ensure correct date format.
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

    ///Saves a new vacation.
    private void saveNewVacation(){
        String title = txtTitle.getText().toString().trim();
        String hotel = txtHotel.getText().toString().trim();
        Date start   = DateFmt.parseStrict(txtStart.getText().toString());
        Date end     = DateFmt.parseStrict(txtEnd.getText().toString());
        boolean alertStart = swAlertStart.isChecked();
        boolean alertEnd   = swAlertEnd.isChecked();

        if (start == null) { txtStart.setError("Use " + DateFmt.PATTERN); return; }
        if (end == null)   { txtEnd.setError("Use " + DateFmt.PATTERN);   return; }
        if (!end.after(start)) { txtEnd.setError("End date must be AFTER start date"); return; }

        Executors.newSingleThreadExecutor().execute(() -> {
            // Insert and get real ID (make sure your DAO returns long)
            Vacation vNew = new Vacation(title, 0, hotel, DateFmt.format(start), DateFmt.format(end));
            long newId = repository.insertVacationReturnId(vNew);
            int vacId  = (int)newId;

            // Optional: normalize fire time
            Date startAt9 = atNineAmLocal(vNew.getStartDate());
            Date endAt9   = atNineAmLocal(vNew.getEndDate());

            // Schedule only if switches are on (permission gating inside your helper)
            scheduleVacationAlarmsIfPermitted(vacId, title, startAt9, alertStart, endAt9, alertEnd);

            runOnUiThread(this::finish);
        });
    }

    ///Saves changes to an existing vacation.
    private void saveEditedVacation(int vacationId) {
        String title = txtTitle.getText().toString().trim();
        String hotel = txtHotel.getText().toString().trim();
        Date start   = DateFmt.parseStrict(txtStart.getText().toString());
        Date end     = DateFmt.parseStrict(txtEnd.getText().toString());
        boolean alertStart = swAlertStart.isChecked();
        boolean alertEnd   = swAlertEnd.isChecked();

        if (start == null) { txtStart.setError("Use " + DateFmt.PATTERN); return; }
        if (end == null)   { txtEnd.setError("Use " + DateFmt.PATTERN);   return; }
        if (!end.after(start)) { txtEnd.setError("End date must be AFTER start date"); return; }

        Executors.newSingleThreadExecutor().execute(() -> {
            if (existingVacation == null) {
                runOnUiThread(() -> Toast.makeText(this, "Vacation not found.", Toast.LENGTH_SHORT).show());
                return;
            }

            existingVacation.setVacationTitle(title);
            existingVacation.setHotelName(hotel);
            existingVacation.setStartDate(DateFmt.format(start));
            existingVacation.setEndDate(DateFmt.format(end));
            repository.updateVacation(existingVacation);

            //ASN
            Date startAt9 = atNineAmLocal(existingVacation.getStartDate());
            Date endAt9   = atNineAmLocal(existingVacation.getEndDate());

            // Cancel old alarms, then reschedule based on switches
            AlarmHelper.cancelVacationStart(getApplicationContext(), vacationId);
            AlarmHelper.cancelVacationEnd(getApplicationContext(),   vacationId);

            scheduleVacationAlarmsIfPermitted(
                    vacationId,
                    title,
                    startAt9,
                    alertStart,
                    endAt9,
                    alertEnd);

            runOnUiThread(this::finish);
        });
    }

    //ASN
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
    /// ****** Notifications Code ******

    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            schedulePendingAlertIfExist();
        }
    }

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    schedulePendingAlertIfExist();
                }
            });

    private void schedulePendingAlertIfExist(){
        if(isPendingStartEnabled)
            AlarmHelper.scheduleVacationStart(this,pendingVacationId, pendingTitle, pendingStart);
        if(isPendingEndEnabled)
            AlarmHelper.scheduleVacationEnd(this, pendingVacationId,pendingTitle, pendingEnd);
    }

    private boolean ensureExactAlarmAllowed() {
        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (!am.canScheduleExactAlarms()) {
                /// Sends user to Settings to approve exact alarms
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(i);
                return false;
            }
        }
        return true;
    }

    private void scheduleVacationAlarmsIfPermitted(int vacId, String title,
                                                   Date startAt, boolean alertStart,
                                                   Date endAt,   boolean alertEnd) {

        if (Build.VERSION.SDK_INT >= 33 &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            /// Defers until permission returns via launcher
            pendingVacationId = vacId;
            pendingTitle = title;
            pendingStart = startAt;
            pendingEnd = endAt;
            isPendingStartEnabled = alertStart;
            isPendingEndEnabled = alertEnd;

            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            return;
        }

        ///Exact alarm permission
        if (!ensureExactAlarmAllowed()) {
            pendingVacationId = vacId;
            pendingTitle = title;
            pendingStart = startAt;
            pendingEnd = endAt;
            isPendingStartEnabled = alertStart;
            isPendingEndEnabled = alertEnd;
            return;
        }
        else{
            pendingVacationId = vacId;
            pendingTitle = title;
            pendingStart = startAt;
            pendingEnd = endAt;
            isPendingStartEnabled = alertStart;
            isPendingEndEnabled = alertEnd;
        }
        schedulePendingAlertIfExist();
    }


    private Date atNineAmLocal(String yyyyMmDd) {
        Date d = DateFmt.parseStrict(yyyyMmDd);
        if (d == null) return null;

        java.time.ZoneId zone = java.time.ZoneId.systemDefault();
        java.time.LocalDate ld = java.time.Instant.ofEpochMilli(d.getTime()).atZone(zone).toLocalDate();
        java.time.ZonedDateTime zdt = ld.atTime(9, 0).atZone(zone);
        return new Date(zdt.toInstant().toEpochMilli());
    }

    /// ****** End Notifications Code ******

//ASN Remove after testing
//    //Used to test if Notifications are going through.
//    private void testVacationEndIn10s() {
//        int testId = 999999;
//        String testTitle = "Vacation Test";
//        if (Build.VERSION.SDK_INT >= 33 &&
//                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
//                        PackageManager.PERMISSION_GRANTED) {
//            // ask first or just return
//            return;
//        }
//        if (Build.VERSION.SDK_INT >= 31) {
//            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
//            if (!am.canScheduleExactAlarms()) {
//                startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
//                return;
//            }
//        }
//        AlarmHelper.scheduleVacationEnd(getApplicationContext(), testId, testTitle,
//                new Date(System.currentTimeMillis() + 10_000L));
//    }

}
