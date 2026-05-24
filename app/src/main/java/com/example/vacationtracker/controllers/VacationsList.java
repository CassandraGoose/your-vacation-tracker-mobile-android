package com.example.vacationtracker.controllers;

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
import com.example.vacationtracker.entities.Vacation;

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

        mRepository = new Repository(getApplication());
        // todo remove this lol
//        Vacation testVacation = new Vacation("Amsterdam Trip", "Hotel Rockwell", "05/06/2027", "06/06/2026");
//        Vacation testVacation2 = new Vacation("Tokyo in December", "Hotel Name", "12/12/2027", "12/18/2027");
//
//        mRepository.insert(testVacation);
//        mRepository.insert(testVacation2);
        RecyclerView recyclerView = findViewById(R.id.vacationListRecycler);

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
    }
}