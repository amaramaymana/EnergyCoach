package com.example.energycoach.repositories;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import com.example.energycoach.R;
import com.example.energycoach.database.AppDatabase;
import com.example.energycoach.interfaces.RepositoryCallback;

abstract class BaseRepository {

    protected final Application application;
    protected final AppDatabase database;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    protected BaseRepository(Application application) {
        this.application = application;
        this.database = AppDatabase.getInstance(application);
    }

    protected void runAsync(Runnable work) {
        AppDatabase.databaseExecutor.execute(work);
    }

    protected <T> void postSuccess(RepositoryCallback<T> callback, T result) {
        if (callback != null) {
            mainHandler.post(() -> callback.onSuccess(result));
        }
    }

    protected <T> void postError(RepositoryCallback<T> callback) {
        if (callback != null) {
            String message = application.getString(R.string.error_generic);
            mainHandler.post(() -> callback.onError(message));
        }
    }
}