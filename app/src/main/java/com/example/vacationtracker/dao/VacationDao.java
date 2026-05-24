package com.example.vacationtracker.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.vacationtracker.entities.Vacation;

import java.util.List;

@Dao
public interface VacationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Vacation vacation);

    // todo add order by start date?
    @Query("SELECT * FROM vacation")
    LiveData<List<Vacation>> getAllVacations();
}
