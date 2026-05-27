package com.example.vacationtracker.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.vacationtracker.dao.ExcursionDao;
import com.example.vacationtracker.dao.VacationDao;
import com.example.vacationtracker.entities.Excursion;
import com.example.vacationtracker.entities.Vacation;
import com.example.vacationtracker.services.DateConverter;

@Database(entities = { Vacation.class, Excursion.class }, version = 11, exportSchema = false)
@TypeConverters({DateConverter.class })
public abstract class DatabaseBuilder extends RoomDatabase {
    public abstract VacationDao vacationDao();
    public abstract ExcursionDao excursionDao();

    private static volatile DatabaseBuilder INSTANCE;

    public static DatabaseBuilder getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (DatabaseBuilder.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), DatabaseBuilder.class, "vacationtracker.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }

        return INSTANCE;
    }
}
