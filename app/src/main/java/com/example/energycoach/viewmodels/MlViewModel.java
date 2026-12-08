package com.example.energycoach.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.ml.MlResult;
import com.example.energycoach.repositories.MlRepository;
import com.example.energycoach.utils.SessionManager;

public class MlViewModel extends AndroidViewModel {

    private final MlRepository repository;
    private final long userId;
    private final MutableLiveData<MlResult> result = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);

    public MlViewModel(@NonNull Application application) {
        super(application);
        repository = new MlRepository(application);
        userId = new SessionManager(application).getUserId();
    }

    /** Dernière estimation (null avant la première demande). */
    public LiveData<MlResult> getResult() {
        return result;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public void estimate() {
        if (Boolean.TRUE.equals(loading.getValue())) {
            return;
        }
        loading.setValue(true);
        repository.estimate(userId, System.currentTimeMillis(), new RepositoryCallback<MlResult>() {
            @Override
            public void onSuccess(MlResult value) {
                loading.setValue(false);
                result.setValue(value);
            }

            @Override
            public void onError(String message) {
                loading.setValue(false);
                result.setValue(MlResult.error());
            }
        });
    }
}