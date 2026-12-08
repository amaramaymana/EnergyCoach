package com.example.energycoach.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.models.RecommendationWithTask;
import com.example.energycoach.planning.PlanningResult;
import com.example.energycoach.repositories.PlanningRepository;
import com.example.energycoach.repositories.RecommendationRepository;
import com.example.energycoach.utils.SessionManager;

import java.util.List;

public class PlanningViewModel extends AndroidViewModel {

    private final PlanningRepository planningRepository;
    private final long userId;
    private final LiveData<List<RecommendationWithTask>> proposals;
    private final MutableLiveData<PlanningResult> lastResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public PlanningViewModel(@NonNull Application application) {
        super(application);
        planningRepository = new PlanningRepository(application);
        userId = new SessionManager(application).getUserId();
        proposals = new RecommendationRepository(application).observePending(userId);
    }

    /** Propositions en attente (lecture seule dans cette phase). */
    public LiveData<List<RecommendationWithTask>> getProposals() {
        return proposals;
    }

    /** Résultat de la dernière génération (null avant la première). */
    public LiveData<PlanningResult> getLastResult() {
        return lastResult;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void clearError() {
        error.setValue(null);
    }

    public void generate() {
        if (Boolean.TRUE.equals(loading.getValue())) {
            return;
        }
        loading.setValue(true);
        planningRepository.generate(userId, System.currentTimeMillis(),
                new RepositoryCallback<PlanningResult>() {
                    @Override
                    public void onSuccess(PlanningResult result) {
                        loading.setValue(false);
                        lastResult.setValue(result);
                    }

                    @Override
                    public void onError(String message) {
                        loading.setValue(false);
                        error.setValue(message);
                    }
                });
    }
}