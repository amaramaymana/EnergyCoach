package com.example.energycoach.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.repositories.EnergyLogRepository;
import com.example.energycoach.utils.SessionManager;

import java.util.List;

public class EnergyLogViewModel extends AndroidViewModel {

    private final EnergyLogRepository repository;
    private final long userId;
    private final LiveData<List<EnergyLog>> logs;
    private final LiveData<EnergyLog> latest;

    public EnergyLogViewModel(@NonNull Application application) {
        super(application);
        repository = new EnergyLogRepository(application);
        userId = new SessionManager(application).getUserId();
        logs = repository.observeAll(userId);
        latest = repository.observeLatest(userId);
    }

    /** Historique complet, du plus récent au plus ancien. */
    public LiveData<List<EnergyLog>> getLogs() {
        return logs;
    }

    /** Dernière saisie (null s'il n'y en a aucune). */
    public LiveData<EnergyLog> getLatest() {
        return latest;
    }

    /** Charge une saisie. Retourne null si elle n'existe pas ou n'appartient pas à l'utilisateur. */
    public void loadLog(long logId, RepositoryCallback<EnergyLog> callback) {
        repository.findById(logId, new RepositoryCallback<EnergyLog>() {
            @Override
            public void onSuccess(EnergyLog log) {
                if (log != null && log.getUserId() != userId) {
                    log = null;
                }
                callback.onSuccess(log);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public void createLog(EnergyLog log, RepositoryCallback<Long> callback) {
        log.setUserId(userId);
        repository.insert(log, callback);
    }

    public void updateLog(EnergyLog log, RepositoryCallback<Boolean> callback) {
        repository.update(log, callback);
    }

    public void deleteLog(EnergyLog log, RepositoryCallback<Boolean> callback) {
        repository.delete(log, callback);
    }
}