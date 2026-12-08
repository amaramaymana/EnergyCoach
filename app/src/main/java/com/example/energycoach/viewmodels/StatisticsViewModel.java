package com.example.energycoach.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.entities.Task;
import com.example.energycoach.models.StatsResult;
import com.example.energycoach.repositories.EnergyLogRepository;
import com.example.energycoach.repositories.TaskRepository;
import com.example.energycoach.utils.SessionManager;
import com.example.energycoach.utils.StatisticsCalculator;
import com.example.energycoach.utils.StatisticsCalculator.Period;

import java.util.List;

public class StatisticsViewModel extends AndroidViewModel {

    private final MutableLiveData<Period> period = new MutableLiveData<>(Period.DAYS);
    private final LiveData<List<EnergyLog>> logs;
    private final LiveData<List<Task>> tasks;
    private final MediatorLiveData<StatsResult> result = new MediatorLiveData<>();

    public StatisticsViewModel(@NonNull Application application) {
        super(application);
        long userId = new SessionManager(application).getUserId();
        logs = new EnergyLogRepository(application).observeAll(userId);
        tasks = new TaskRepository(application).observeAll(userId);

        // Recalcule dès qu'une des trois sources change
        result.addSource(logs, value -> recompute());
        result.addSource(tasks, value -> recompute());
        result.addSource(period, value -> recompute());
    }

    public LiveData<StatsResult> getResult() {
        return result;
    }

    public Period getPeriod() {
        Period current = period.getValue();
        return current == null ? Period.DAYS : current;
    }

    public void setPeriod(Period newPeriod) {
        if (newPeriod != getPeriod()) {
            period.setValue(newPeriod);
        }
    }

    private void recompute() {
        List<EnergyLog> logList = logs.getValue();
        List<Task> taskList = tasks.getValue();
        Period current = period.getValue();
        if (logList == null || taskList == null || current == null) {
            return;
        }
        result.setValue(StatisticsCalculator.compute(
                logList, taskList, current, System.currentTimeMillis()));
    }
}