package com.example.d308vacationplanner.UI;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.widget.SwitchCompat;
import android.widget.TextView;
import android.widget.Toast;

import com.example.d308vacationplanner.DateFmt;
import androidx.appcompat.app.AppCompatActivity;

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
        TextView header = findViewById(R.id.excursionEdit_title);

        if (excursionId == -1) {
            // New excursion
            setTitle("New Excursion");
            header.setText("New Excursion");
        } else {
            // Editing existing excursion
            setTitle("Edit Excursion");
            header.setText("Edit Excursion");
        }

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

                 // derive vacationId if not supplied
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

        //Sets cancel button and returns to previous screen.
        findViewById(R.id.btnCancelExcursion).setOnClickListener(v->{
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

    private void saveEditedExcursion() {
        if (existingExcursion == null) {
            Toast.makeText(this, "Excursion not loaded.", Toast.LENGTH_SHORT).show();
            return;
        }

        final String title = txtTitle.getText().toString().trim();
        final Date   dateObj = DateFmt.parseStrict(txtDate.getText().toString());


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

            final Vacation vFinal = v;

            Date start = DateFmt.parseStrict(vFinal.getStartDate());
            Date end   = DateFmt.parseStrict(vFinal.getEndDate());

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
        // valid → update
            existingExcursion.setExcursionTitle(title);
            existingExcursion.setDate(DateFmt.format(dateObj));
            repository.updateExcursion(existingExcursion);
            runOnUiThread(this::finish);
        });

        AlarmHelper.scheduleExcursion(this, excursionId, title, dateObj);
    }

    private void saveNewExcursion() {
        if(!ensureVacationCached())
            return;

        String title = txtTitle.getText().toString().trim();
        Date dateObj = DateFmt.parseStrict(txtDate.getText().toString());

        if (!validateExcursionInVacation(dateObj))
            return;

        Excursion e = new Excursion(
                0,                      // new id
                title,
                DateFmt.format(dateObj),// store as formatted string consistently
                vacationId
        );

        boolean alertExc = swAlertExcursion.isChecked();

        runOnUiThread(()-> ensureNotificationPermission());
        if(alertExc){
            AlarmHelper.scheduleExcursion(Edit_Excursion.this, excursionId, title, dateObj);
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            repository.insertExcursion(e);
            runOnUiThread(this::finish);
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
    private void ensureNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        1001
                );
            }
        }
    }
}
