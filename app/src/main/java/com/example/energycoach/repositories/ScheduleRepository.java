package com.example.energycoach.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.energycoach.dao.ScheduleDao;
import com.example.energycoach.entities.Schedule;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.models.ScheduleWithTask;

import java.util.List;

public class ScheduleRepository extends BaseRepository {

    private final ScheduleDao scheduleDao;

    public ScheduleRepository(Application application) {
        super(application);
        scheduleDao = database.scheduleDao();
    }

    public LiveData<List<ScheduleWithTask>> observeForDay(long userId, long dayStart) {
        return scheduleDao.observeForDay(userId, dayStart);
    }

    public void insert(Schedule schedule, RepositoryCallback<Long> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, scheduleDao.insert(schedule));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void update(Schedule schedule, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, scheduleDao.update(schedule) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void delete(Schedule schedule, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, scheduleDao.delete(schedule) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void findOverlapping(long userId, long start, long end,
                                RepositoryCallback<List<Schedule>> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, scheduleDao.findOverlapping(userId, start, end));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void findForDay(long userId, long dayStart,
                           RepositoryCallback<List<ScheduleWithTask>> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, scheduleDao.findForDay(userId, dayStart));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }
}