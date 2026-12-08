package com.example.energycoach.notifications;

import android.content.Context;

import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public final class ReminderScheduler {

    private static final String UNIQUE_NAME = "energycoach_reminders";

    private ReminderScheduler() {
    }

    /** Planifie la vérification périodique (15 min, minimum imposé par Android). Sans doublon. */
    public static void schedule(Context context) {
        PeriodicWorkRequest request =
                new PeriodicWorkRequest.Builder(ReminderWorker.class, 15, TimeUnit.MINUTES).build();
        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP, request);
    }

    /** Lance une vérification immédiate (test) : ignore les heures calmes et la mémoire anti-doublon. */
    public static void checkNow(Context context) {
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInputData(new Data.Builder()
                        .putBoolean(ReminderWorker.KEY_FORCE, true)
                        .build())
                .build();
        WorkManager.getInstance(context.getApplicationContext()).enqueue(request);
    }
}