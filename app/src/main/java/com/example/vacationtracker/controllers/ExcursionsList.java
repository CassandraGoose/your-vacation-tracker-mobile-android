package com.example.vacationtracker.controllers;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationtracker.R;
import com.example.vacationtracker.adapters.ExcursionAdapter;
import com.example.vacationtracker.database.Repository;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ExcursionsList extends AppCompatActivity {
    private Repository repository;
    private int vacationID;

    private String vacationTitle;
    private long vacationStart, vacationEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_excursions_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        vacationID = getIntent().getIntExtra("vacationID", -1);
        vacationTitle = getIntent().getStringExtra("vacationTitle");
        vacationStart = getIntent().getLongExtra("vacationStart", -1);
        vacationEnd = getIntent().getLongExtra("vacationEnd", -1);

        TextView titleHeader = findViewById(R.id.vacationTitleHeader);
        TextView datesHeader = findViewById(R.id.vacationDatesHeader);
        TextView noExcursionsMessage = findViewById(R.id.noExcursionsMessage);

        titleHeader.setText(vacationTitle);
        SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        String startDate = formatter.format(new Date(vacationStart));
        String endDate = formatter.format(new Date(vacationEnd));
        datesHeader.setText(startDate + " - " + endDate);
        repository = new Repository(getApplication());

        RecyclerView excursionRecycler = findViewById(R.id.excurusionListRecycler);
        ExcursionAdapter excursionAdapter = new ExcursionAdapter(this);
        excursionRecycler.setAdapter(excursionAdapter);
        excursionRecycler.setLayoutManager(new LinearLayoutManager(this));

        repository.getmAllExcursionsForVacation(vacationID).observe(this, excursions -> {
            excursionAdapter.setmExcursions(excursions);

            if (excursions == null || excursions.isEmpty()) {
                noExcursionsMessage.setVisibility(View.VISIBLE);
            } else {
                noExcursionsMessage.setVisibility(View.INVISIBLE);
            }
        });

        ExtendedFloatingActionButton addExcursionFloatingButton = findViewById(R.id.addExcursionFab);

        if (vacationID == -1) {
            addExcursionFloatingButton.setVisibility(View.GONE);
        }

        addExcursionFloatingButton.setOnClickListener(v -> {
            Intent intent = new Intent(ExcursionsList.this, ExcursionDetails.class);
            intent.putExtra("vacationID", vacationID);
            intent.putExtra("vacationStart", vacationStart);
            intent.putExtra("vacationEnd", vacationEnd);
            startActivity(intent);
        });

        findViewById(R.id.addExcursionFab).setOnClickListener(v -> {
            Intent intent = new Intent(ExcursionsList.this, ExcursionDetails.class);
            intent.putExtra("vacationID", vacationID);
            intent.putExtra("vacationStart", vacationStart);
            intent.putExtra("vacationEnd", vacationEnd);
            startActivity(intent);
        });
    }
}