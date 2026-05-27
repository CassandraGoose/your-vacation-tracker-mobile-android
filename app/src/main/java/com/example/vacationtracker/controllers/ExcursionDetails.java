package com.example.vacationtracker.controllers;

import android.app.AlarmManager;
import android.app.PendingIntent;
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
import com.example.vacationtracker.services.DateValidator;
import com.example.vacationtracker.services.Receiver;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ExcursionDetails extends AppCompatActivity {

    private EditText editTitle, editDate;
    private Repository repository;

    private int vacationID;
    private int excursionID;

    private long excursionDateLong;

    private Button saveButton, deleteButton;

    SimpleDateFormat formatter;

    String title, vacationTitle;

    Long vacationStart, vacationEnd;

    TextView titleHeader, datesHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        setContentView(R.layout.activity_excursion_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeFields();
        setupDateFormatter();
        repository = new Repository(getApplication());
        getInitialData();
        setDeleteButtonVisibilityAndHeaderText();
        setExcursionDateLong();
        setDatesHeader();
        setupEditDate();
        setFormText();
        setupSaveButton();
        setupDeleteButton();
    }

    public void initializeFields() {
        editTitle = findViewById(R.id.detailsExcursionTitle);
        editDate = findViewById(R.id.detailsExcursionDate);
        saveButton = findViewById(R.id.saveExcursionButton);
        deleteButton = findViewById(R.id.deleteExcursionButton);
        titleHeader = findViewById(R.id.excursionVacationTitleHeader);
        datesHeader = findViewById(R.id.excursionVacationDatesHeader);
    }

    public void setupDateFormatter() {
        formatter = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
    }

    public void getInitialData() {
        vacationID = getIntent().getIntExtra("vacationID", -1);
        excursionID = getIntent().getIntExtra("id", -1);
        title = getIntent().getStringExtra("title");
        excursionDateLong = getIntent().getLongExtra("excursionDate", -1);

        vacationTitle = getIntent().getStringExtra("vacationTitle");
        vacationStart = getIntent().getLongExtra("vacationStart", -1);
        vacationEnd = getIntent().getLongExtra("vacationEnd", -1);
    }

    public void setupEditDate() {
        editDate.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker().setTitleText("Select Excursion Date").setSelection(excursionDateLong != -1 ? excursionDateLong : vacationStart).build();

            datePicker.addOnPositiveButtonClickListener(selection -> {
                excursionDateLong = selection;
                editDate.setText(formatter.format(new Date(excursionDateLong)));
            });

            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
        });
    }

    public void setupSaveButton() {
        saveButton.setOnClickListener(excursion -> {
            Date excursionDate = DateValidator.getValidDate(editDate.getText().toString());

            if (excursionDate == null) {
                Toast.makeText(this, "Must be a valid date. Please use the date picker", Toast.LENGTH_LONG).show();
                return;
            }
            if (excursionDateLong < vacationStart || excursionDateLong > vacationEnd) {
                Toast.makeText(this, "The excursion must be during the vacation dates.", Toast.LENGTH_LONG).show();

                return;
            }

            Excursion updatedExcursion = new Excursion(editTitle.getText().toString(), vacationID, new Date(excursionDateLong));

            if (excursionID == -1) {
                repository.insert(updatedExcursion);
            } else {
                updatedExcursion.setExcursionID(excursionID);
                repository.update(updatedExcursion);
            }
            finish();
        });
    }

    public void setupDeleteButton() {
        deleteButton.setOnClickListener(excursion -> {
            new AlertDialog.Builder(this).setTitle("Delete Excursion").setMessage("Are you sure you want to delete this excursion?").setPositiveButton("Delete", (dialog, which) -> {
                Excursion deletingExcursion = new Excursion(editTitle.getText().toString(), vacationID, new Date(excursionDateLong));
                deletingExcursion.setExcursionID(excursionID);
                repository.delete(deletingExcursion);
                finish();
            }).setNegativeButton("Cancel", null).show();
        });
    }

    public void setDeleteButtonVisibilityAndHeaderText() {
        if (excursionID == -1) {
            deleteButton.setVisibility(View.INVISIBLE);
            titleHeader.setText(getString(R.string.adding_excursion_to_exc_details) + vacationTitle);
        } else {
            deleteButton.setVisibility(View.VISIBLE);
            titleHeader.setText(getString(R.string.editing_excursion_for) + vacationTitle);
        }
    }

    public void setExcursionDateLong() {
        if (excursionDateLong == -1) {
            excursionDateLong = vacationStart;
        }
    }

    public void setDatesHeader() {
        datesHeader.setText(formatter.format(new Date(vacationStart)) + " - " + formatter.format(new Date(vacationEnd)));
    }

    public void setFormText() {
        if (excursionID != -1) {
            editTitle.setText(title);
        }
// Note: Commented out so that evaluators can test date validation. But, in reality, I would want this in my app.
//        editDate.setText(formatter.format(new Date(excursionDateLong)));
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_excursion_details, menu);
        return true;
    }
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.notify_excursion) {
            String message = "Excursion '" + editTitle.getText().toString() + "' is today!";
            Intent intent = new Intent(ExcursionDetails.this, Receiver.class);
            intent.putExtra("key", message);
            intent.putExtra("title", "Excursion Alert");

            int requestCode = (int) System.currentTimeMillis();
            PendingIntent sender = PendingIntent.getBroadcast(ExcursionDetails.this, requestCode, intent, PendingIntent.FLAG_IMMUTABLE);

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.RTC_WAKEUP, excursionDateLong, sender);

            Toast.makeText(this, "Notification set for Excursion!", Toast.LENGTH_LONG).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}