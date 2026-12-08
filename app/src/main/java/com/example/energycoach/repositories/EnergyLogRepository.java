package com.example.energycoach.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.energycoach.dao.EnergyLogDao;
import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.interfaces.RepositoryCallback;

import java.util.List;

public class EnergyLogRepository extends BaseRepository {

    private final EnergyLogDao energyLogDao;

    public EnergyLogRepository(Application application) {
        super(application);
        energyLogDao = database.energyLogDao();
    }

    public LiveData<List<EnergyLog>> observeAll(long userId) {
        return energyLogDao.observeAll(userId);
    }

    public LiveData<EnergyLog> observeLatest(long userId) {
        return energyLogDao.observeLatest(userId);
    }

    public LiveData<List<EnergyLog>> observeBetween(long userId, long start, long end) {
        return energyLogDao.observeBetween(userId, start, end);
    }

    public LiveData<Double> observeAverageSleep(long userId, long start, long end) {
        return energyLogDao.observeAverageSleep(userId, start, end);
    }

    /** Retourne la saisie, ou null si elle n'existe pas. */
    public void findById(long id, RepositoryCallback<EnergyLog> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, energyLogDao.findById(id));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void insert(EnergyLog log, RepositoryCallback<Long> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, energyLogDao.insert(log));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void update(EnergyLog log, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, energyLogDao.update(log) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void delete(EnergyLog log, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, energyLogDao.delete(log) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void findLatest(long userId, RepositoryCallback<EnergyLog> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, energyLogDao.findLatest(userId));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void count(long userId, RepositoryCallback<Integer> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, energyLogDao.count(userId));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }
}