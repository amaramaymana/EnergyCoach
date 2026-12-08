package com.example.energycoach.models;

/** Statistiques calculées pour une période (jours ou semaines). */
public class StatsResult {

    /** Étiquette de chaque période (ex. « 07/12 »). */
    public final String[] labels;

    /** Énergie moyenne par période, NaN si aucune saisie. */
    public final double[] energy;

    /** Fatigue moyenne par période, NaN si aucune saisie. */
    public final double[] fatigue;

    /** Nombre de tâches terminées par période. */
    public final int[] completed;

    /** Taux de réalisation (0 à 100) par période, NaN si aucune donnée. */
    public final double[] completionRate;

    /** Nombre de tâches par priorité : index 0 = basse, 1 = moyenne, 2 = haute, 3 = urgente. */
    public final int[] priorityCounts;

    /** Sommeil moyen en heures, NaN si aucune saisie. */
    public final double averageSleep;

    public final int sleepSamples;
    public final int logCount;
    public final int totalCompleted;

    public StatsResult(String[] labels, double[] energy, double[] fatigue, int[] completed,
                       double[] completionRate, int[] priorityCounts, double averageSleep,
                       int sleepSamples, int logCount, int totalCompleted) {
        this.labels = labels;
        this.energy = energy;
        this.fatigue = fatigue;
        this.completed = completed;
        this.completionRate = completionRate;
        this.priorityCounts = priorityCounts;
        this.averageSleep = averageSleep;
        this.sleepSamples = sleepSamples;
        this.logCount = logCount;
        this.totalCompleted = totalCompleted;
    }

    public static boolean hasValue(double[] values) {
        for (double value : values) {
            if (!Double.isNaN(value)) {
                return true;
            }
        }
        return false;
    }
}