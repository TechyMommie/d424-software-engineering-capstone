package com.example.d308vacationplanner.UI;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.d308vacationplanner.Adapter_Excursion;
import com.example.d308vacationplanner.Adapter_Vacation;
import com.example.d308vacationplanner.DateFmt;
import com.example.d308vacationplanner.ExcursionItemClickListener;
import com.example.d308vacationplanner.R;
import com.example.d308vacationplanner.database.Repository;
import com.example.d308vacationplanner.entities.Excursion;
import com.example.d308vacationplanner.entities.Vacation;
import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Detail_Vacation extends AppCompatActivity implements ExcursionItemClickListener {
    RecyclerView recyclerView;
    Repository repository;
    private Vacation currentVacation;
    private int lastExcursionCount = 0;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private List<Excursion> currentExcursions = new ArrayList<>();
    Adapter_Excursion excursionAdapter;
    Adapter_Vacation vacationAdapter;
    private TextView txtTitle, txtHotel, txtStart,txtEnd;
    public static final String EXTRA_VACATION_ID =
            "com.example.d308vacationplanner.vacationId";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vacation_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.getMenu().clear();
        toolbar.inflateMenu(R.menu.menu_vacation_detail);

        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_share) {
                shareVacation();
                return true;
            }
            return false;
        });
        //setSupportActionBar(topAppBar);

        int vacationId = getIntent().getIntExtra(EXTRA_VACATION_ID, -1);
        if (vacationId == -1) {
            Toast.makeText(this, "Missing vacation id", Toast.LENGTH_SHORT).show();//Remove
            finish();
            return;
        }

        //Bind text editors.
        txtTitle = findViewById(R.id.title_txt);
        txtHotel = findViewById(R.id.hotel_txt);
        txtStart = findViewById(R.id.start_txt);
        txtEnd = findViewById(R.id.end_txt);

        recyclerView = findViewById(R.id.VacationViewExcursionRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        excursionAdapter = new Adapter_Excursion(new ArrayList<>());
        excursionAdapter.setClickListener(this);
        recyclerView.setAdapter(excursionAdapter);

        //Instantiate repository.
        repository = new Repository(getApplication());
        repository.getVacation(vacationId).observe(this, v-> {
            if(v == null) return;
            currentVacation = v;

            //Set text editors.
            txtTitle.setText(v.getVacationTitle());
            txtHotel.setText(v.getHotelName());
            txtStart.setText(DateFmt.format(v.getStartDate()));
            txtEnd.setText(DateFmt.format(v.getEndDate()));
        });

        repository.getAssociatedExcursions(vacationId).observe(this,excursions -> {
            if (excursions == null) return;
            lastExcursionCount = excursions.size();
            currentExcursions = new ArrayList<>(excursions);
            excursionAdapter.setData(excursions);
        });

        //Open vacation edit view.
        findViewById(R.id.btnVacationEdit).setOnClickListener(v->{
            Intent i = new Intent(Detail_Vacation.this, Edit_Vacation.class);
            i.putExtra(Detail_Vacation.EXTRA_VACATION_ID, vacationId);
            startActivity(i);
        });

        // Alert user before deleting vacation (block if excursions exist).
        findViewById(R.id.btnVacationDelete).setOnClickListener(v -> {
            if (currentVacation == null) {
                Toast.makeText(this, "Nothing to delete.", Toast.LENGTH_SHORT).show();
                return;
            }

            //Check excursions.
            final int count = lastExcursionCount;

            final String msg = (count > 0)
                    ? "This vacation has " + count + " excursion" + (count == 1 ? "" : "s")
                    + " and cannot be deleted. Delete its excursions first."
                    : "This cannot be undone.";

            // Display message.//ASN consider changing the buttons here if has excursions or displaying a different message.
            new AlertDialog.Builder(this)
                    .setTitle("Delete this vacation?")
                    .setMessage(msg)
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (count > 0) {
                            // Block deletion when excursions exist
                            Toast.makeText(this,
                                    "Blocked: remove associated excursions first.",
                                    Toast.LENGTH_LONG).show();
                        }  else {
                            // Do the actual delete off the main thread
                            io.execute(() -> {
                                boolean deleted = repository.tryDeleteVacation(currentVacation.getVacationId());
                                runOnUiThread(() -> {
                                    if (deleted) {
                                        Toast.makeText(this, "Vacation deleted.", Toast.LENGTH_SHORT).show();
                                        finish();
                                    } else {
                                        Toast.makeText(this, "Could not delete (it may now have excursions).", Toast.LENGTH_LONG).show();
                                    }
                                });
                            });
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });


        //Open excursion empty edit view.
        findViewById(R.id.btnAddExcursion).setOnClickListener(v->{
            Intent i = new Intent(Detail_Vacation.this,Edit_Excursion.class);
            i.putExtra(Detail_Vacation.EXTRA_VACATION_ID, vacationId);
            startActivity(i);
        });
    }

    //Open excursion edit view with data loaded for the excursion clicked.
    @Override
    public void onClick(View v, int pos) {
        Excursion clicked = excursionAdapter.getItem(pos);
        Intent i = new Intent(Detail_Vacation.this, Detail_Excursion.class);
        i.putExtra(Detail_Excursion.EXTRA_EXCURSION_ID, clicked.getExcursionId());
        startActivity(i);
    }

    //Email Share******************

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_detail, menu);
        return true;
    }

    private void shareVacation(){
        Vacation v = currentVacation;
        try {
            if(currentVacation == null){
                Toast.makeText(this,"Vacation details are not available.", Toast.LENGTH_SHORT).show();
                return;
            }


            String subject = "Trip: "+ v.getVacationTitle();
            String body = buildShareText(v,currentExcursions);

            if (body == null || body.trim().isEmpty()) {
                Toast.makeText(this, "Nothing to share yet.", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
            sendIntent.putExtra(Intent.EXTRA_TEXT, body);

            Intent chooser = Intent.createChooser(sendIntent, "Share vacation via");
            startActivity(chooser);
        }
        catch (Exception ex) {
            // Quick safety net so the app doesn’t hard-crash while you’re wiring things up
            android.util.Log.e("Detail_Vacation", "shareVacation crash", ex);
            Toast.makeText(this, "Couldn’t share: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void shareEmail(String subject, String body){
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:"));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(emailIntent, "Send email"));
    }

    private String buildShareText(Vacation v, @Nullable List<Excursion> excursions) {
        java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("MM/dd/yyyy", java.util.Locale.getDefault());

        StringBuilder sb = new StringBuilder();
        sb.append("Vacation: ").append(orEmpty(v.getVacationTitle())).append("\n");

        String hotel = v.getHotelName();
        if (!isEmpty(hotel)) sb.append("Hotel: ").append(hotel.trim()).append("\n");

        // Handle different possible types for your date fields (Date or String)
        Object s = v.getStartDate();
        Object e = v.getEndDate();
        String sTxt = fmtDate(df, s);
        String eTxt = fmtDate(df, e);
        if (!isEmpty(sTxt) && !isEmpty(eTxt)) {
            sb.append("Dates: ").append(sTxt).append(" - ").append(eTxt).append("\n");
        }

        if (excursions != null && !excursions.isEmpty()) {
            sb.append("\nPlanned Excursions:\n");
            for (Excursion ex : excursions) {
                sb.append(" • ").append(orEmpty(ex.getExcursionTitle()));
                String exDate = fmtDate(df, ex.getDate());
                if (!isEmpty(exDate)) sb.append(" (").append(exDate).append(")");
                // If you have location/notes, you can append similarly.
                sb.append("\n");
            }
        }

        sb.append("\n— shared from D308 Vacation Planner");
        return sb.toString();
    }

    private String fmtDate(java.text.SimpleDateFormat df, @Nullable Object val) {
        if (val == null) return "";
        try {
            if (val instanceof java.util.Date) {
                return df.format((java.util.Date) val);
            }
            // If you store dates as Strings already, return them as-is (or parse if you prefer)
            if (val instanceof String) {
                String s = ((String) val).trim();
                if (s.isEmpty()) return "";
                // If you have a project helper like DateFmt.format(Object) you can call it here:
                return DateFmt.format(s);
                // return DateFmt.format(val);  // <- if it exists and returns a nice string
                //return s; // fallback: use the string as-is
            }
            if (val instanceof Long) { // epoch millis case
                return df.format(new java.util.Date((Long) val));
            }
        } catch (Exception ignore) {}
        return "";
    }

    private boolean isEmpty(@Nullable String s) { return s == null || s.trim().isEmpty(); }
    private String orEmpty(@Nullable String s) { return s == null ? "" : s; }

    //end Email Share **********************************
    //ASN
    public void enterExcursions(View v){
        Intent intent = new Intent(Detail_Vacation.this,Detail_Excursion.class);
        startActivity(intent);
    }


}
