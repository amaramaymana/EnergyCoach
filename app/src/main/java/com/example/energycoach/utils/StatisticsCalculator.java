package com.example.energycoach.utils;

import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.entities.Task;
import com.example.energycoach.models.StatsResult;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Calcule les statistiques à partir des saisies et des tâches. Aucune dépendance Android. */
public final class StatisticsCalculator {

    public enum Period {
        /** 7 derniers jours, un point par jour. */
        DAYS,
        /** 4 dernières périodes de 7 jours, un point par période. */
        WEEKS
    }

    public static final int DAYS_COUNT = 7;
    public static final int WEEKS_COUNT = 4;

    private StatisticsCalculator() {
    }

    public static StatsResult compute(List<EnergyLog> logs, List<Task> tasks,
                                      Period period, long now) {
        final int count = period == Period.DAYS ? DAYS_COUNT : WEEKS_COUNT;
        final int bucketDays = period == Period.DAYS ? 1 : 7;
        final long today = DateHelper.startOfDay(now);

        long[] starts = new long[count];
        long[] ends = new long[count];
        String[] labels = new String[count];
        SimpleDateFormat labelFormat = new SimpleDateFormat("dd/MM", Locale.FRENCH);
        for (int i = 0; i < count; i++) {
            int daysBeforeToday = bucketDays * (count - i) - 1;
            starts[i] = addDays(today, -daysBeforeToday);
            ends[i] = addDays(starts[i], bucketDays);
            labels[i] = labelFormat.format(new Date(starts[i]));
        }

        double[] energySum = new double[count];
        double[] fatigueSum = new double[count];
        int[] logsPerBucket = new int[count];
        double sleepSum = 0;
        int sleepSamples = 0;
        int logCount = 0;

        if (logs != null) {
            for (EnergyLog log : logs) {
                int bucket = bucketOf(log.getDateTime(), starts, ends);
                if (bucket < 0) {
                    continue;
                }
                energySum[bucket] += log.getEnergyLevel();
                fatigueSum[bucket] += log.getFatigueLevel();
                logsPerBucket[bucket]++;
                sleepSum += log.getSleepDuration();
                sleepSamples++;
                logCount++;
            }
        }

        double[] energy = new double[count];
        double[] fatigue = new double[count];
        for (int i = 0; i < count; i++) {
            if (logsPerBucket[i] == 0) {
                energy[i] = Double.NaN;
                fatigue[i] = Double.NaN;
            } else {
                energy[i] = energySum[i] / logsPerBucket[i];
                fatigue[i] = fatigueSum[i] / logsPerBucket[i];
            }
        }

        int[] completed = new int[count];
        int[] missed = new int[count];
        int[] priorityCounts = new int[4];

        if (tasks != null) {
            for (Task task : tasks) {
                int status = task.getStatus();
                if (status == Task.STATUS_DONE) {
                    int bucket = bucketOf(task.getCompletedAt(), starts, ends);
                    if (bucket >= 0) {
                        completed[bucket]++;
                    }
                } else if ((status == Task.STATUS_TODO || status == Task.STATUS_IN_PROGRESS)
                        && task.getDeadline() > 0) {
                    int bucket = bucketOf(task.getDeadline(), starts, ends);
                    if (bucket >= 0) {
                        missed[bucket]++;
                    }
                }
                if (status != Task.STATUS_CANCELLED) {
                    int index = Math.max(0, Math.min(3, task.getPriority() - 1));
                    priorityCounts[index]++;
                }
            }
        }

        double[] rate = new double[count];
        int totalCompleted = 0;
        for (int i = 0; i < count; i++) {
            int total = completed[i] + missed[i];
            rate[i] = total == 0 ? Double.NaN : 100.0 * completed[i] / total;
            totalCompleted += completed[i];
        }

        double averageSleep = sleepSamples == 0 ? Double.NaN : sleepSum / sleepSamples;

        return new StatsResult(labels, energy, fatigue, completed, rate, priorityCounts,
                averageSleep, sleepSamples, logCount, totalCompleted);
    }

    /** Index de la période contenant la date, ou -1 si elle est hors de l'intervalle. */
    private static int bucketOf(long time, long[] starts, long[] ends) {
        for (int i = 0; i < starts.length; i++) {
            if (time >= starts[i] && time < ends[i]) {
                return i;
            }
        }
        return -1;
    }

    private static long addDays(long dayStart, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(dayStart);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTimeInMillis();
    }
}