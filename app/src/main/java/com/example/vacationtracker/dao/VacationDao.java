package com.example.vacationtracker.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;

import com.example.vacationtracker.entities.Vacation;

@Dao
public interface VacationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Vacation vacation);
}
