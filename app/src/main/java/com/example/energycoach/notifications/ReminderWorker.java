package com.example.energycoach.notifications;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.energycoach.R;
import com.example.energycoach.database.AppDatabase;
import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.entities.Recommendation;
import com.example.energycoach.entities.Schedule;
import com.example.energycoach.entities.Task;
import com.example.energycoach.models.ScheduleWithTask;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.utils.SessionManager;
import com.example.energycoach.utils.TaskLabels;

import java.util.ArrayList;
import java.util.List;

/** Vérifie périodiquement s'il faut envoyer un rappel. Ne fait rien si personne n'est connecté. */
public class ReminderWorker extends Worker {

    public static final String KEY_FORCE = "force";
    private static final String TAG = "ReminderWorker";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        try {
            SessionManager session = new SessionManager(context);
            if (!session.isLoggedIn()) {
                return Result.success();
            }
            boolean force = getInputData().getBoolean(KEY_FORCE, false);
            long now = System.currentTimeMillis();
            NotificationPrefs prefs = new NotificationPrefs(context);

            if (force) {
                prefs.clearSent();
            } else {
                prefs.pruneSent(now);
                if (ReminderRules.isQuietTime(now)) {
                    return Result.success();
                }
            }

            long userId = session.getUserId();
            AppDatabase db = AppDatabase.getInstance(context);

            if (prefs.isTaskRemindersEnabled()) {
                checkTaskReminders(context, db, prefs, userId, now);
            }
            if (prefs.isDeadlineAlertsEnabled()) {
                checkDeadlines(context, db, prefs, userId, now);
            }
            if (prefs.isEnergyReminderEnabled()) {
                checkEnergy(context, db, prefs, userId, now);
            }
            if (prefs.isPlanningEnabled()) {
                checkPlanning(context, db, prefs, userId, now);
            }
        } catch (Exception e) {
            // Jamais de plantage : la prochaine vérification aura lieu dans ~15 min
            Log.e(TAG, "Erreur pendant la vérification des rappels", e);
        }
        return Result.success();
    }

    private void checkTaskReminders(Context context, AppDatabase db, NotificationPrefs prefs,
                                    long userId, long now) {
        List<ScheduleWithTask> items = new ArrayList<>();
        // Aujourd'hui et demain : couvre le passage de minuit
        items.addAll(db.scheduleDao().findForDay(userId, DateHelper.startOfDay(now)));
        items.addAll(db.scheduleDao().findForDay(userId, DateHelper.startOfNextDay(now)));

        for (ScheduleWithTask item : items) {
            Schedule schedule = item.schedule;
            Task task = item.task;
            if (task == null || schedule.getStatus() != Schedule.STATUS_PLANNED
                    || !TaskLabels.isPending(task)) {
                continue;
            }
            if (!ReminderRules.isTaskReminderDue(schedule.getStartTime(), now)) {
                continue;
            }
            String key = "task_" + userId + "_" + schedule.getId() + "_" + schedule.getStartTime();
            if (prefs.wasSent(key)) {
                continue;
            }
            String time = DateHelper.formatMinutes(
                    ReminderRules.minutesOfDay(schedule.getStartTime()));
            if (NotificationHelper.show(context, NotificationHelper.CHANNEL_TASKS, key.hashCode(),
                    context.getString(R.string.notif_task_title),
                    context.getString(R.string.notif_task_text, task.getTitle(), time),
                    R.id.planningFragment)) {
                prefs.markSent(key, now);
            }
        }
    }

    private void checkDeadlines(Context context, AppDatabase db, NotificationPrefs prefs,
                                long userId, long now) {
        for (Task task : db.taskDao().findPending(userId)) {
            if (!ReminderRules.isDeadlineAlertDue(task.getDeadline(), now)) {
                continue;
            }
            String key = "deadline_" + userId + "_" + task.getId() + "_" + task.getDeadline();
            if (prefs.wasSent(key)) {
                continue;
            }
            if (NotificationHelper.show(context, NotificationHelper.CHANNEL_DEADLINES,
                    key.hashCode(),
                    context.getString(R.string.notif_deadline_title),
                    context.getString(R.string.notif_deadline_text, task.getTitle(),
                            DateHelper.formatDate(task.getDeadline())),
                    R.id.tasksFragment)) {
                prefs.markSent(key, now);
            }
        }
    }

    private void checkEnergy(Context context, AppDatabase db, NotificationPrefs prefs,
                             long userId, long now) {
        EnergyLog latest = db.energyLogDao().findLatest(userId);
        long latestTime = latest == null ? 0L : latest.getDateTime();
        if (!ReminderRules.isEnergyReminderDue(now, prefs.getEnergyReminderMinutes(), latestTime)) {
            return;
        }
        String key = "energy_" + userId + "_" + DateHelper.startOfDay(now);
        if (prefs.wasSent(key)) {
            return;
        }
        if (NotificationHelper.show(context, NotificationHelper.CHANNEL_ENERGY, key.hashCode(),
                context.getString(R.string.notif_energy_title),
                context.getString(R.string.notif_energy_text),
                R.id.energyJournalFragment)) {
            prefs.markSent(key, now);
        }
    }

    private void checkPlanning(Context context, AppDatabase db, NotificationPrefs prefs,
                               long userId, long now) {
        if (!ReminderRules.isPlanningSummaryDue(now)) {
            return;
        }
        long today = DateHelper.startOfDay(now);

        // Créneaux acceptés restant à faire aujourd'hui
        int remaining = 0;
        long firstStart = Long.MAX_VALUE;
        for (ScheduleWithTask item : db.scheduleDao().findForDay(userId, today)) {
            if (item.task == null || item.schedule.getStatus() != Schedule.STATUS_PLANNED
                    || !TaskLabels.isPending(item.task) || item.schedule.getEndTime() <= now) {
                continue;
            }
            remaining++;
            firstStart = Math.min(firstStart, item.schedule.getStartTime());
        }
        String planKey = "plan_" + userId + "_" + today;
        if (remaining > 0 && !prefs.wasSent(planKey)) {
            String time = DateHelper.formatMinutes(ReminderRules.minutesOfDay(firstStart));
            if (NotificationHelper.show(context, NotificationHelper.CHANNEL_PLANNING,
                    planKey.hashCode(),
                    context.getString(R.string.notif_plan_title),
                    context.getString(R.string.notif_plan_text, remaining, time),
                    R.id.planningFragment)) {
                prefs.markSent(planKey, now);
            }
        }

        // Propositions en attente de décision
        int proposals = 0;
        for (Recommendation recommendation : db.recommendationDao().findPending(userId)) {
            if (recommendation.getSuggestedEnd() > now) {
                proposals++;
            }
        }
        String proposalKey = "proposals_" + userId + "_" + today;
        if (proposals > 0 && !prefs.wasSent(proposalKey)) {
            if (NotificationHelper.show(context, NotificationHelper.CHANNEL_PLANNING,
                    proposalKey.hashCode(),
                    context.getString(R.string.notif_proposals_title),
                    context.getString(R.string.notif_proposals_text, proposals),
                    R.id.recommendationsFragment)) {
                prefs.markSent(proposalKey, now);
            }
        }
    }
}