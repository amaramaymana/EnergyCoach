package com.example.energycoach.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.energycoach.R;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.models.RecommendationWithTask;
import com.example.energycoach.models.ScheduleWithTask;
import com.example.energycoach.repositories.RecommendationRepository;
import com.example.energycoach.repositories.RecommendationRepository.Outcome;
import com.example.energycoach.repositories.ScheduleRepository;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.utils.SessionManager;

import java.util.List;

public class RecommendationViewModel extends AndroidViewModel {

    private final RecommendationRepository repository;
    private final long userId;
    private final LiveData<List<RecommendationWithTask>> proposals;
    private final LiveData<List<ScheduleWithTask>> todaySchedule;
    private final MutableLiveData<Integer> message = new MutableLiveData<>();

    /** Évite les doubles appuis pendant qu'une action est en cours. */
    private boolean busy = false;

    public RecommendationViewModel(@NonNull Application application) {
        super(application);
        repository = new RecommendationRepository(application);
        userId = new SessionManager(application).getUserId();
        proposals = repository.observePending(userId);
        todaySchedule = new ScheduleRepository(application)
                .observeForDay(userId, DateHelper.startOfDay(System.currentTimeMillis()));
    }

    /** Propositions en attente, dans l'ordre chronologique. */
    public LiveData<List<RecommendationWithTask>> getProposals() {
        return proposals;
    }

    /** Créneaux acceptés pour aujourd'hui (Dashboard). */
    public LiveData<List<ScheduleWithTask>> getTodaySchedule() {
        return todaySchedule;
    }

    /** Identifiant d'un texte (string) à afficher, ou null. */
    public LiveData<Integer> getMessage() {
        return message;
    }

    public void clearMessage() {
        message.setValue(null);
    }

    public void accept(long recommendationId) {
        if (busy) {
            return;
        }
        busy = true;
        repository.accept(userId, recommendationId, callbackFor(R.string.reco_accepted));
    }

    public void refuse(long recommendationId) {
        if (busy) {
            return;
        }
        busy = true;
        repository.refuse(userId, recommendationId, callbackFor(R.string.reco_refused));
    }

    public void reschedule(long recommendationId, int newStartMinutes) {
        if (busy) {
            return;
        }
        busy = true;
        repository.reschedule(userId, recommendationId, newStartMinutes,
                System.currentTimeMillis(), callbackFor(R.string.reco_modified));
    }

    private RepositoryCallback<Outcome> callbackFor(@StringRes int okMessage) {
        return new RepositoryCallback<Outcome>() {
            @Override
            public void onSuccess(Outcome outcome) {
                busy = false;
                message.setValue(messageFor(outcome, okMessage));
            }

            @Override
            public void onError(String errorMessage) {
                busy = false;
                message.setValue(R.string.error_generic);
            }
        };
    }

    @StringRes
    private int messageFor(Outcome outcome, @StringRes int okMessage) {
        switch (outcome) {
            case CONFLICT:
                return R.string.reco_error_conflict;
            case PAST:
                return R.string.reco_error_past;
            case OUT_OF_DAY:
                return R.string.reco_error_out_of_day;
            case INVALID:
                return R.string.reco_error_invalid;
            default:
                return okMessage;
        }
    }
}