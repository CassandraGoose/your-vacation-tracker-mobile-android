package com.example.vacationtracker.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.vacationtracker.entities.Excursion;
import com.example.vacationtracker.entities.Vacation;

import java.util.List;

@Dao
public interface ExcursionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Excursion excursion);

    @Update
    void update(Excursion excursion);

    @Delete
    void delete(Excursion excursion);

    // todo add order by start date?
    @Query("SELECT * FROM excursion WHERE vacationID = :vacationId")
    LiveData<List<Excursion>> getAllExcursionsForVacation(int vacationId);
}
