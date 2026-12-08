package com.example.energycoach.repositories;

import android.app.Application;

import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.entities.Recommendation;
import com.example.energycoach.entities.Schedule;
import com.example.energycoach.entities.Task;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.models.ScheduleWithTask;
import com.example.energycoach.planning.EnergyState;
import com.example.energycoach.planning.PlannedSlot;
import com.example.energycoach.planning.PlanningResult;
import com.example.energycoach.planning.SchedulePlanner;
import com.example.energycoach.utils.DateHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PlanningRepository extends BaseRepository {

    public PlanningRepository(Application application) {
        super(application);
    }

    /** Génère le planning et enregistre les propositions (en attente). */
    public void generate(long userId, long now, RepositoryCallback<PlanningResult> callback) {
        runAsync(() -> {
            try {
                long dayStart = SchedulePlanner.chooseDay(now);
                long dayEnd = DateHelper.startOfNextDay(dayStart);

                List<Task> pending = database.taskDao().findPending(userId);
                EnergyLog latest = database.energyLogDao().findLatest(userId);
                List<Schedule> busy = database.scheduleDao().findOverlapping(userId, dayStart, dayEnd);

                Set<Long> plannedIds = new HashSet<>();
                for (ScheduleWithTask item : database.scheduleDao().findForDay(userId, dayStart)) {
                    plannedIds.add(item.schedule.getTaskId());
                }

                PlanningResult result =
                        new SchedulePlanner().plan(pending, latest, busy, plannedIds, now, dayStart);

                EnergyState state = result.getState();
                final List<Recommendation> recommendations = new ArrayList<>();
                for (PlannedSlot slot : result.getPlaced()) {
                    Recommendation recommendation = new Recommendation();
                    recommendation.setTaskId(slot.getTask().getId());
                    recommendation.setSuggestedStart(slot.getStart());
                    recommendation.setSuggestedEnd(slot.getEnd());
                    recommendation.setExplanation(slot.getExplanation());
                    recommendation.setAccepted(Recommendation.PENDING);
                    recommendation.setEnergyLevelUsed(state.hasData() ? state.getEnergy() : 0);
                    recommendation.setCreatedAt(now);
                    recommendations.add(recommendation);
                }

                database.runInTransaction(() -> {
                    database.recommendationDao().deletePending(userId);
                    database.recommendationDao().insertAll(recommendations);
                });

                postSuccess(callback, result);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }
}