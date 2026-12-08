package com.example.energycoach.repositories;

import android.app.Application;

import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.ml.MlApiClient;
import com.example.energycoach.ml.MlResult;

import java.util.List;

public class MlRepository extends BaseRepository {

    public MlRepository(Application application) {
        super(application);
    }

    /** Lit l'historique puis interroge le serveur (hors du thread principal). */
    public void estimate(long userId, long targetTime, RepositoryCallback<MlResult> callback) {
        runAsync(() -> {
            try {
                List<EnergyLog> logs =
                        database.energyLogDao().findBetween(userId, 0L, Long.MAX_VALUE);
                postSuccess(callback, MlApiClient.estimate(logs, targetTime));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }
}