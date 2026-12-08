package com.example.energycoach.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.energycoach.dao.RecommendationDao;
import com.example.energycoach.dao.ScheduleDao;
import com.example.energycoach.entities.Recommendation;
import com.example.energycoach.entities.Schedule;
import com.example.energycoach.entities.Task;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.models.RecommendationWithTask;
import com.example.energycoach.utils.DateHelper;

import java.util.List;

public class RecommendationRepository extends BaseRepository {

    /** Résultat d'une action sur une recommandation. */
    public enum Outcome {
        OK,
        /** Chevauchement avec un créneau accepté ou une autre proposition. */
        CONFLICT,
        /** Proposition introuvable, déjà traitée, ou tâche plus disponible. */
        INVALID,
        /** Nouvelle heure déjà passée. */
        PAST,
        /** Le créneau dépasserait minuit. */
        OUT_OF_DAY
    }

    private static final long MIN_MS = 60_000L;
    private static final String MODIFIED_MARKER = "Raison de la proposition initiale : ";

    private final RecommendationDao recommendationDao;
    private final ScheduleDao scheduleDao;

    public RecommendationRepository(Application application) {
        super(application);
        recommendationDao = database.recommendationDao();
        scheduleDao = database.scheduleDao();
    }

    public LiveData<List<RecommendationWithTask>> observePending(long userId) {
        return recommendationDao.observePending(userId);
    }

    public void replacePending(long userId, List<Recommendation> newOnes,
                               RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                database.runInTransaction(() -> {
                    recommendationDao.deletePending(userId);
                    recommendationDao.insertAll(newOnes);
                });
                postSuccess(callback, true);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void update(Recommendation recommendation, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, recommendationDao.update(recommendation) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void delete(Recommendation recommendation, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, recommendationDao.delete(recommendation) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    // ----- Actions de l'utilisateur -----

    /** Accepte la proposition : crée le créneau et marque la recommandation comme acceptée. */
    public void accept(long userId, long recommendationId, RepositoryCallback<Outcome> callback) {
        runAsync(() -> {
            try {
                Outcome outcome = database.runInTransaction(() -> {
                    Recommendation rec = recommendationDao.findById(recommendationId);
                    if (!isActionable(rec, userId)) {
                        return Outcome.INVALID;
                    }
                    if (!scheduleDao.findOverlapping(
                            userId, rec.getSuggestedStart(), rec.getSuggestedEnd()).isEmpty()) {
                        return Outcome.CONFLICT;
                    }
                    Schedule schedule = new Schedule();
                    schedule.setTaskId(rec.getTaskId());
                    schedule.setDate(DateHelper.startOfDay(rec.getSuggestedStart()));
                    schedule.setStartTime(rec.getSuggestedStart());
                    schedule.setEndTime(rec.getSuggestedEnd());
                    schedule.setStatus(Schedule.STATUS_PLANNED);
                    scheduleDao.insert(schedule);

                    rec.setAccepted(Recommendation.ACCEPTED);
                    recommendationDao.update(rec);
                    return Outcome.OK;
                });
                postSuccess(callback, outcome);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    /** Refuse la proposition. */
    public void refuse(long userId, long recommendationId, RepositoryCallback<Outcome> callback) {
        runAsync(() -> {
            try {
                Outcome outcome = database.runInTransaction(() -> {
                    Recommendation rec = recommendationDao.findById(recommendationId);
                    if (!isActionable(rec, userId)) {
                        return Outcome.INVALID;
                    }
                    rec.setAccepted(Recommendation.REFUSED);
                    recommendationDao.update(rec);
                    return Outcome.OK;
                });
                postSuccess(callback, outcome);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    /**
     * Déplace la proposition à une nouvelle heure de début (minutes depuis minuit),
     * le même jour et avec la même durée.
     */
    public void reschedule(long userId, long recommendationId, int newStartMinutes, long now,
                           RepositoryCallback<Outcome> callback) {
        runAsync(() -> {
            try {
                Outcome outcome = database.runInTransaction(() -> {
                    Recommendation rec = recommendationDao.findById(recommendationId);
                    if (!isActionable(rec, userId)) {
                        return Outcome.INVALID;
                    }
                    long duration = rec.getSuggestedEnd() - rec.getSuggestedStart();
                    long dayStart = DateHelper.startOfDay(rec.getSuggestedStart());
                    long newStart = dayStart + newStartMinutes * MIN_MS;
                    long newEnd = newStart + duration;

                    if (newEnd > DateHelper.startOfNextDay(dayStart)) {
                        return Outcome.OUT_OF_DAY;
                    }
                    if (newStart < now - MIN_MS) {
                        return Outcome.PAST;
                    }
                    if (!scheduleDao.findOverlapping(userId, newStart, newEnd).isEmpty()) {
                        return Outcome.CONFLICT;
                    }
                    for (Recommendation other : recommendationDao.findPending(userId)) {
                        if (other.getId() != rec.getId()
                                && newStart < other.getSuggestedEnd()
                                && newEnd > other.getSuggestedStart()) {
                            return Outcome.CONFLICT;
                        }
                    }

                    String base = rec.getExplanation();
                    int marker = base.indexOf(MODIFIED_MARKER);
                    if (marker >= 0) {
                        base = base.substring(marker + MODIFIED_MARKER.length());
                    }
                    rec.setSuggestedStart(newStart);
                    rec.setSuggestedEnd(newEnd);
                    rec.setExplanation("Créneau modifié par vos soins : début à "
                            + DateHelper.formatMinutes(newStartMinutes) + ". "
                            + MODIFIED_MARKER + base);
                    recommendationDao.update(rec);
                    return Outcome.OK;
                });
                postSuccess(callback, outcome);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    /** Vrai si la recommandation existe, est en attente, appartient à l'utilisateur et sa tâche est active. */
    private boolean isActionable(Recommendation rec, long userId) {
        if (rec == null || rec.getAccepted() != Recommendation.PENDING) {
            return false;
        }
        Task task = database.taskDao().findById(rec.getTaskId());
        return task != null
                && task.getUserId() == userId
                && (task.getStatus() == Task.STATUS_TODO
                || task.getStatus() == Task.STATUS_IN_PROGRESS);
    }
}