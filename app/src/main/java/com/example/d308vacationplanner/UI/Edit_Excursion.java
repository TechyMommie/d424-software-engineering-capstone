package com.example.d308vacationplanner.UI;
import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.widget.SwitchCompat;
import android.widget.Toast;
import android.provider.Settings;
import android.app.AlarmManager;

import com.example.d308vacationplanner.DateFmt;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.d308vacationplanner.Notifications.AlarmHelper;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;
import com.example.d308vacationplanner.entities.Vacation;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.Executors;

public class Edit_Excursion extends AppCompatActivity {
    private EditText txtTitle,txtDate;
    private SwitchCompat swAlertExcursion;
    private int pendingExcursionId;
    private String pendingTitle;
    private Date pendingStart;
    private boolean isPendingAlertEnabled;
    private Repository repository;
    private Vacation currentVacation;
    private int excursionId = -1;
    private int vacationId = -1;
    private Excursion existingExcursion;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        Log.d("Edit","Edit_Excursion onCreate()");
        setContentView(R.layout.activity_excursion_detail_edit);
        ensureNotificationPermission();

        repository = new Repository(getApplication());

        excursionId = getIntent().getIntExtra(Detail_Excursion.EXTRA_EXCURSION_ID, -1);
        vacationId = getIntent().getIntExtra(Detail_Vacation.EXTRA_VACATION_ID, -1);

        Button btnSave = findViewById(R.id.btnSaveExcursion);

        if (excursionId == -1)
            setTitle("New Excursion");
        else
            setTitle("Edit Excursion");

        //Bind text editors.
        txtTitle = findViewById(R.id.title_edittext);
        txtDate = findViewById(R.id.date_editext);
        swAlertExcursion =findViewById(R.id.swAlertExcursion);

        attachDatePicker(txtDate);

        //If an excursion exist, load the date.
        if(excursionId != -1){
             repository.getExcursion(excursionId).observe(this,e->{
                 if(e == null)return;
                 existingExcursion = e;

                 txtTitle.setText(e.getExcursionTitle());
                 txtDate.setText(e.getDate());

                 if (vacationId == -1) {
                     vacationId = e.getVacationId();
                     Log.d("Edit_Excursion", "derived vacationId=" + vacationId + " from excursion");
                 }

             });

            btnSave.setOnClickListener(v-> saveEditedExcursion());
        }
        else if (vacationId != -1) {
            repository.getVacation(vacationId).observe(this, v -> currentVacation = v);
            btnSave.setOnClickListener(v -> saveNewExcursion());
        }
        else {
            Toast.makeText(this, "Missing Ids (vacation/excursion).", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        //ASN Testing
//        if (ensureExactAlarmAllowed()) {
//            scheduleExcursionTestIn10s();
//        }
//       scheduleExcursionTestIn10s();


        //Sets cancel button and returns to previous screen.
        findViewById(R.id.btnCancelExcursion).setOnClickListener(v->{
            setResult(RESULT_CANCELED);
            finish();
        });

    }

    //ASN Remove after testing
    //TEST==================================================
//    private void scheduleExcursionTestIn10s() {
//        int testId = 999999;
//        String testTitle = "Excursion Test";
//
//        Date dateIn10s = new Date(System.currentTimeMillis() + 10_000L);
//        try {
//            AlarmHelper.scheduleExcursion(getApplicationContext(), testId, testTitle, dateIn10s);
//            Toast.makeText(this, "Scheduled test notification for ~10s from now.", Toast.LENGTH_SHORT).show();
//        } catch (Exception ex) {
//            Log.e("Edit_Excursion", "Failed to schedule test notification", ex);
//            Toast.makeText(this, "Failed to schedule test. Check Logcat.", Toast.LENGTH_SHORT).show();
//        }
//    }

    //TEST====================================================

    ///Attaches date picker to ensure correct date format.
    private void attachDatePicker(EditText field) {
        field.setInputType(InputType.TYPE_NULL);
        field.setFocusable(false);
        field.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            Date existing = DateFmt.parseStrict(field.getText().toString()); // keep parse in DateFmt

            if (existing != null)
                cal.setTime(existing);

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

    ///Saves a new excursion.
    private void saveNewExcursion() {
        if (!ensureVacationCached()) return;

        String title = txtTitle.getText().toString().trim();
        Date dateObj = DateFmt.parseStrict(txtDate.getText().toString());
        if (!validateExcursionInVacation(dateObj)) return;

        boolean alertExc = swAlertExcursion.isChecked();

        Executors.newSingleThreadExecutor().execute(() -> {
            Excursion e = new Excursion(0, title, DateFmt.format(dateObj), vacationId);
            long newId = repository.insertExcursionReturnId(e);

            if (alertExc && newId > 0) {
                try {
                    AlarmHelper.scheduleExcursion(getApplicationContext(), (int)newId, title, dateObj);
                } catch (Exception ex) {
                    Log.e("Edit_Excursion", "Failed to schedule new excursion", ex);
                }
            }

            runOnUiThread(this::finish);
        });
    }

    ///Saves changes to an existing excursion.
    private void saveEditedExcursion() {
        if (existingExcursion == null) {
            Toast.makeText(this, "Excursion not loaded.", Toast.LENGTH_SHORT).show();
            return;
        }

        final String title = txtTitle.getText().toString().trim();
        final Date   dateObj = DateFmt.parseStrict(txtDate.getText().toString());
        boolean alertExcursion = swAlertExcursion.isChecked();

        Executors.newSingleThreadExecutor().execute(() -> {
            Vacation v = currentVacation;
            if (v == null && vacationId != -1) {
                v = repository.getVacationByIdSync(vacationId);
                currentVacation = v;
            }

            if (v == null || dateObj == null) {
                final String msg = (v == null)
                        ? "Parent vacation not found."
                        : "Please select an excursion date.";
                runOnUiThread(() ->
                        Toast.makeText(Edit_Excursion.this, msg, Toast.LENGTH_SHORT).show()
                );
                return;
            }

            Date start = DateFmt.parseStrict(v.getStartDate());
            Date end   = DateFmt.parseStrict(v.getEndDate());

            boolean invalid = (start == null || end == null) ||
                    dateObj.before(start) || dateObj.after(end);
            if (invalid) {
                runOnUiThread(() ->
                        Toast.makeText(Edit_Excursion.this,
                                "Excursion date must be between the vacation start and end dates.",
                                Toast.LENGTH_LONG).show()
                );
                return;
            }

            existingExcursion.setExcursionTitle(title);
            existingExcursion.setDate(DateFmt.format(dateObj));
            repository.updateExcursion(existingExcursion);

            AlarmHelper.cancelExcursion(getApplicationContext(), excursionId);

            scheduleExcursionAlarmIfPermitted(excursionId,title,dateObj,alertExcursion);

            try {
                AlarmHelper.scheduleExcursion(
                        getApplicationContext(),
                        existingExcursion.getExcursionId(),
                        title,
                        dateObj);
            } catch (Exception ex) {
                Log.e("Edit_Excursion", "Failed to schedule excursion", ex);
            }

            runOnUiThread(Edit_Excursion.this::finish);
        });

    }


    private boolean ensureVacationCached() {
        if (currentVacation == null && vacationId != -1) {
            currentVacation = repository.getVacationByIdSync(vacationId);
            Log.d("Edit_Excursion", "sync fetched vacation: " + (currentVacation != null));
        }
        if (currentVacation == null) {
            Toast.makeText(this, "Parent vacation not found.", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    ///Validates whether the excursion can be saved.
    private boolean validateExcursionInVacation(Date excursionDate){
        if (excursionDate == null) {
            Toast.makeText(this,"Please select an excursion date.", Toast.LENGTH_SHORT).show();
            return false;
        }

        Date start = DateFmt.parseStrict(currentVacation.getStartDate());
        Date end   = DateFmt.parseStrict(currentVacation.getEndDate());

        if (start == null || end == null) {
            Toast.makeText(this, "Vacation dates are invalid.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (excursionDate.before(start) || excursionDate.after(end)) {
            Toast.makeText(this, "Excursion date must be between the vacation start and end dates.", Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

    /// ****** Notification Code ******

    private void scheduleExcursionAlarmIfPermitted(int excursionId, String title, Date start, boolean alert)
    {
        if (Build.VERSION.SDK_INT >= 33 &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED)
        {
            pendingExcursionId = excursionId;
            pendingTitle = title;
            pendingStart = start;
            isPendingAlertEnabled = true;
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        ///Exact alarm permission
        if(!ensureExactAlarmAllowed()){
            pendingExcursionId = excursionId;
            pendingTitle = title;
            pendingStart = start;
            isPendingAlertEnabled = true;
            return;
        }
        else{
            pendingExcursionId = excursionId;
            pendingTitle = title;
            pendingStart = start;
            isPendingAlertEnabled = true;
        }
        schedulePendingAlertIfExist();
    }

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    schedulePendingAlertIfExist();
                }
            });
    private void schedulePendingAlertIfExist(){
        if(isPendingAlertEnabled)
            AlarmHelper.scheduleExcursion(this,pendingExcursionId, pendingTitle, pendingStart);
    }

    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            schedulePendingAlertIfExist();
        }
    }
    private boolean ensureExactAlarmAllowed() {
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (!am.canScheduleExactAlarms()) {
                // Explain to the user why you need this, then send them to Settings:
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(i); // returns to your app after the user decision
                return false;
            }
        }
        return true;
    }

    /// ****** End Notification Code ******
}
