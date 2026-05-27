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


import com.example.vacationtracker.R;
import com.example.vacationtracker.database.Repository;
import com.example.vacationtracker.entities.Excursion;
import com.example.vacationtracker.entities.Vacation;
import com.example.vacationtracker.services.DateValidator;
import com.example.vacationtracker.services.Receiver;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class VacationDetails extends AppCompatActivity {
    private EditText editTitle, editHotel, editStartDate, editEndDate;
    private TextView excursionWarningText;
    private Repository repository;
    private int vacationID;
    private long startLong, endLong;

    private Button saveButton, deleteButton;

    private List<Excursion> excursionsList;

    private String title, hotel;

    private SimpleDateFormat formatter;

    private ExtendedFloatingActionButton manageExcursionFloatingButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacation_details);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeFields();
        setupDateFormatter();
        repository = new Repository(getApplication());
        getInitialData();
        setDeleteButtonVisibility();
        setupStartDatePicker();
        setupEndDatePicker();
        setupFormText();
        setupSaveButton();
        setupDeleteButton();
        setFloatingButtonVisibility();
        setupFloatingButton();
        getExcursions();
    }

    public void initializeFields() {
        excursionWarningText = findViewById(R.id.excursionWarningText);
        excursionWarningText.setVisibility(View.INVISIBLE);
        editTitle = findViewById(R.id.detailsTitle);
        editHotel = findViewById(R.id.detailsHotel);
        editStartDate = findViewById(R.id.detailsStartDate);
        editEndDate = findViewById(R.id.detailsEndDate);
        saveButton = findViewById(R.id.saveVacationButton);
        deleteButton = findViewById(R.id.deleteVacationButton);
        manageExcursionFloatingButton = findViewById(R.id.manageExcursionFab);
    }

    public void getInitialData() {
        vacationID = getIntent().getIntExtra("id", -1);
        title = getIntent().getStringExtra("title");
        hotel = getIntent().getStringExtra("hotel");
        startLong = getIntent().getLongExtra("startDate", -1);
        endLong = getIntent().getLongExtra("endDate", -1);
    }

    public void setupDateFormatter() {
        formatter = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

    public void setupStartDatePicker() {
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
    }

    public void setupEndDatePicker() {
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
    }

    public void setupSaveButton() {
        saveButton.setOnClickListener(vacation -> {
            Date startDate = DateValidator.getValidDate(editStartDate.getText().toString());
            Date endDate = DateValidator.getValidDate(editEndDate.getText().toString());

            if (startDate == null || endDate == null) {
                Toast.makeText(this, "Date must be a valid date. Please use the date picker.", Toast.LENGTH_LONG).show();
                return;
            }
            if (endDate.getTime() < startDate.getTime()) {
                Toast.makeText(this, "The End Date cannot be before the Start Date of the vacation.", Toast.LENGTH_LONG).show();
                return;
            }

            Vacation updatedVacation = new Vacation(editTitle.getText().toString(), editHotel.getText().toString(), new Date(startLong), new Date(endLong));


            if (vacationID == -1) {
                repository.insert(updatedVacation);
                deleteButton.setVisibility(View.GONE);
            } else {
                updatedVacation.setVacationID(vacationID);
                repository.update(updatedVacation);
            }
            finish();
        });
    }

    public void setupDeleteButton() {
        deleteButton.setOnClickListener(vacation -> {
            new AlertDialog.Builder(this).setTitle("Delete Vacation").setMessage("Are you sure you want to delete this vacation?").setPositiveButton("Delete", (dialog, which) -> {
                Vacation deletingVacation = new Vacation(editTitle.getText().toString(), editHotel.getText().toString(), new Date(startLong), new Date(endLong));
                deletingVacation.setVacationID(vacationID);
                repository.delete(deletingVacation);
                finish();
            }).setNegativeButton("Cancel", null).show();
        });
    }

    public void setupFloatingButton() {
        manageExcursionFloatingButton.setOnClickListener(v -> {
            Intent intent = new Intent(VacationDetails.this, ExcursionsList.class);
            intent.putExtra("vacationID", vacationID);
            intent.putExtra("vacationTitle", editTitle.getText().toString());
            intent.putExtra("vacationStart", startLong);
            intent.putExtra("vacationEnd", endLong);
            startActivity(intent);
        });
    }

    public void getExcursions() {
        repository.getmAllExcursionsForVacation(vacationID).observe(this, excursions -> {
            int count = (excursions != null) ? excursions.size() : 0;
            excursionsList = excursions;
            manageExcursionFloatingButton.setText(getString(R.string.manage_excursions_vacation_details) + count + ")");


            if (count > 0) {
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

    public void setDeleteButtonVisibility() {
        if (vacationID == -1) {
            deleteButton.setVisibility(View.INVISIBLE);
        } else {
            deleteButton.setVisibility(View.VISIBLE);
        }
    }

    public void setupFormText() {
        if (vacationID != -1) {
            editTitle.setText(title);
            editHotel.setText(hotel);

            editStartDate.setText(formatter.format(new Date(startLong)));
            editEndDate.setText(formatter.format(new Date(endLong)));
        }
    }

    public void setFloatingButtonVisibility() {
        if (vacationID == -1) {
            manageExcursionFloatingButton.setVisibility(View.GONE);
        }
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

        if (id == R.id.notify_end) {
            scheduleNotification(endLong, "Your vacation '" + editTitle.getText().toString() + "' ends today!");
            Toast.makeText(this, "Great! You'll be notified on the Vacation End Date.", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (id == R.id.copyVacationDetails) {
            StringBuilder summary = new StringBuilder();

            summary.append("Vacation: ").append(editTitle.getText().toString()).append("\n");
            summary.append("Hotel: ").append(editHotel.getText().toString()).append("\n");
            summary.append("Dates: ").append(editStartDate.getText().toString()).append(" - ").append(editEndDate.getText().toString()).append("\n");
            summary.append("Excursions:\n");

            if (excursionsList != null && excursionsList.size() > 0) {
                for (Excursion excursion : excursionsList) {
                    String dateString = formatter.format(excursion.getExcursionDate());
                    summary.append("- ").append(excursion.getTitle()).append(" - ").append(dateString).append("\n");
                }
            } else {
                summary.append("No excursions planned for this vacation.");
            }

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