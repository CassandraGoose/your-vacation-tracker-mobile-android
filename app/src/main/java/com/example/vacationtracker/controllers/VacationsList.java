package com.example.vacationtracker.controllers;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vacationtracker.R;
import com.example.vacationtracker.adapters.VacationAdapter;
import com.example.vacationtracker.database.Repository;
import com.example.vacationtracker.entities.Excursion;
import com.example.vacationtracker.entities.Vacation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class VacationsList extends AppCompatActivity {

    private Repository mRepository;

    private VacationAdapter mAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vacations_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        RecyclerView recyclerView = findViewById(R.id.vacationListRecycler);
        FloatingActionButton floatingActionButton = findViewById(R.id.floatingActionButton);

        mRepository = new Repository(getApplication());

        // todo remove this lol
        Vacation testVacation = new Vacation("Amsterdam Trip", "Hotel Rockwell", new Date(1809586800000L), new Date(1809932400000L));
        Vacation testVacation2 = new Vacation("Tokyo in December", "Hotel Name", new Date(1828594800000L), new Date(1829113200000L));

        mRepository.insert(testVacation);
        mRepository.insert(testVacation2);

        mAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(mAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        LiveData<List<Vacation>> allVacations = mRepository.getmAllVacations();

        allVacations.observe(this, new Observer<List<Vacation>>() {
            @Override
            public void onChanged(List<Vacation> vacations) {
                mAdapter.setVacations(vacations);
            }
        });

        floatingActionButton.setOnClickListener(view -> {
            Intent intent = new Intent(VacationsList.this, VacationDetails.class);
            startActivity(intent);
        });
    }
}