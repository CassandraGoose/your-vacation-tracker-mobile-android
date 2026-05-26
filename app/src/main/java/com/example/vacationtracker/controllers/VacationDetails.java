package com.example.vacationtracker.controllers;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationtracker.R;
import com.example.vacationtracker.adapters.ExcursionAdapter;
import com.example.vacationtracker.database.Repository;
import com.example.vacationtracker.entities.Excursion;
import com.example.vacationtracker.entities.Vacation;
import com.example.vacationtracker.services.Receiver;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class VacationDetails extends AppCompatActivity {
    private EditText editTitle, editHotel, editStartDate, editEndDate;
    private TextView excursionWarningText;
    private Repository repository;
    private int vacationID;
    private long startLong, endLong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        excursionWarningText = findViewById(R.id.excursionWarningText);
        excursionWarningText.setVisibility(View.INVISIBLE);

        SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));

        repository = new Repository(getApplication());

        editTitle = findViewById(R.id.detailsTitle);
        editHotel = findViewById(R.id.detailsHotel);
        editStartDate = findViewById(R.id.detailsStartDate);
        editEndDate = findViewById(R.id.detailsEndDate);
        Button saveButton = findViewById(R.id.saveVacationButton);
        Button deleteButton = findViewById(R.id.deleteVacationButton);

        vacationID = getIntent().getIntExtra("id", -1);
        String title = getIntent().getStringExtra("title");
        String hotel = getIntent().getStringExtra("hotel");
        startLong = getIntent().getLongExtra("startDate", -1);
        endLong = getIntent().getLongExtra("endDate", -1);

        editStartDate.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Vacation Start Date")
                    .setSelection(startLong != -1 ? startLong : MaterialDatePicker.todayInUtcMilliseconds())
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                startLong = selection;
                editStartDate.setText(formatter.format(new Date(startLong)));
            });

            datePicker.show(getSupportFragmentManager(), "START_DATE_PICKER");
        });

        editEndDate.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Vacation End Date")
                    .setSelection(endLong != -1 ? endLong : MaterialDatePicker.todayInUtcMilliseconds())
                    .build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                endLong = selection;
                editEndDate.setText(formatter.format(new Date(endLong)));
            });

            datePicker.show(getSupportFragmentManager(), "END_DATE_PICKER");
        });

        if (vacationID != -1) {
            editTitle.setText(title);
            editHotel.setText(hotel);

            editStartDate.setText(formatter.format(new Date(startLong)));
            editEndDate.setText(formatter.format(new Date(endLong)));
        }

        saveButton.setOnClickListener(vacation -> {

            // Note: I used a date picker for my user input collection, so
            // validation is a little weird. I decided to validate by leaning on
            // the simple date format tool provided by Java.
            String startDateString = editStartDate.getText().toString();
            String endDateString = editEndDate.getText().toString();

            Date startDate;
            Date endDate;

            try {
                formatter.setLenient(false);
                startDate = formatter.parse(startDateString);
                endDate = formatter.parse(endDateString);
            } catch (Exception error) {
                Toast.makeText(this, "Must be valid date.", Toast.LENGTH_LONG).show();
                return;
            }

            if (!endDate.after(startDate)) {
                Toast.makeText(this, "The End Date cannot be before the Start Date of the vacation.", Toast.LENGTH_LONG).show();
                return;
            }

            Vacation updatedVacation = new Vacation(editTitle.getText().toString(), editHotel.getText().toString(), new Date(startLong), new Date(endLong));

            updatedVacation.setVacationID(vacationID);

            if (vacationID == -1) {
                repository.insert(updatedVacation);
                deleteButton.setVisibility(View.GONE);
            } else {
                repository.update(updatedVacation);
            }
            finish();
        });
        // todo only show the delete button if we're updating not if we are creating.
        deleteButton.setOnClickListener(vacation -> {
            new AlertDialog.Builder(this).setTitle("Delete Vacation").setMessage("Are you sure you want to delete this vacation?").setPositiveButton("Delete", (dialog, which) -> {
                Vacation deletingVacation = new Vacation(editTitle.getText().toString(), editHotel.getText().toString(), new Date(startLong), new Date(endLong));
                deletingVacation.setVacationID(vacationID);
                repository.delete(deletingVacation);
                finish();
            }).setNegativeButton("Cancel", null).show();
        });

        //todo delete when we can add via the ui. 
//        if (vacationID != -1) {
//                Excursion testExcursion = new Excursion("TEST EXCURSION here", vacationID);
//                repository.insert(testExcursion);
//
//
//        }

        ExtendedFloatingActionButton addExcursionFloatingButton = findViewById(R.id.addExcursionFab);

        if (vacationID == -1) {
            addExcursionFloatingButton.setVisibility(View.GONE);
        }

        addExcursionFloatingButton.setOnClickListener(v -> {
            Intent intent = new Intent(VacationDetails.this, ExcursionDetails.class);
            intent.putExtra("vacationID", vacationID);
            startActivity(intent);
        });
// todo can we put these into methods or something? it's chaos in here.
        RecyclerView excursionRecycler = findViewById(R.id.excurusionListRecycler);
        ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        excursionRecycler.setAdapter(excursionAdapter);
        excursionRecycler.setLayoutManager(new LinearLayoutManager(this));

        repository.getmAllExcursionsForVacation(vacationID).observe(this, excursions -> {
            excursionAdapter.setmExcursions(excursions);
            if (excursions != null && excursions.size() > 0) {
                deleteButton.setEnabled(false);
                deleteButton.setAlpha(0.5f);
                excursionWarningText.setVisibility(View.VISIBLE);
            } else {
                deleteButton.setEnabled(true);
                deleteButton.setAlpha(1.0f);
                excursionWarningText.setVisibility(View.INVISIBLE);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_vacation_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.notify_start) {
            scheduleNotification(startLong, "Your vacation '" + editTitle.getText().toString() + "' starts today!");
            Toast.makeText(this, "Great! You'll be notified on the Vacation Start Date.", Toast.LENGTH_SHORT).show();
            return true;
        }
        // todo make ids all have the same style of name? _ or camel
        if (id == R.id.notify_end) {
            scheduleNotification(startLong, "Your vacation '" + editTitle.getText().toString() + "' ends today!");
            Toast.makeText(this, "Great! You'll be notified on the Vacation End Date.", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (id == R.id.copyVacationDetails) {
            String summary = "Vacation: " + editTitle.getText().toString() + "\n" + "Hotel: " + editHotel.getText().toString() + "\n" + "Dates: " + editStartDate.getText().toString() + " - " + editEndDate.getText().toString();

            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Vacation Details", summary);
            clipboard.setPrimaryClip(clip);

            Toast.makeText(this, "Vacation Details copied to clipboard!", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void scheduleNotification(long time, String message) {
        Intent intent = new Intent(VacationDetails.this, Receiver.class);
        intent.putExtra("key", message);

        int requestCode = (int) System.currentTimeMillis();
        PendingIntent sender = PendingIntent.getBroadcast(VacationDetails.this, requestCode, intent, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        alarmManager.set(AlarmManager.RTC_WAKEUP, time, sender);
    }
}