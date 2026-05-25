package com.example.vacationtracker.database;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.vacationtracker.dao.VacationDao;
import com.example.vacationtracker.entities.Vacation;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Repository {

    private VacationDao mVacationDao;

    private List<Vacation> mAllVacations;

    private static int THREAD_COUNT = 4;

    static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(THREAD_COUNT);
    public Repository(Application app) {
        DatabaseBuilder db = DatabaseBuilder.getDatabase(app);

        mVacationDao = db.vacationDao();
    }

    public LiveData<List<Vacation>> getmAllVacations() {
        return mVacationDao.getAllVacations();
    }
    public void insert(Vacation vacation) {
        databaseExecutor.execute(() -> {
            mVacationDao.insert(vacation);
        });
    }

    public void update(Vacation vacation) {
        databaseExecutor.execute(() -> {
            mVacationDao.update(vacation);
        });
    }

    public void delete(Vacation vacation) {
        databaseExecutor.execute(() -> {
            mVacationDao.delete(vacation);
        });
    }
}
