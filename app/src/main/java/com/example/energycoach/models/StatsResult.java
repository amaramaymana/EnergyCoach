package com.example.energycoach.models;


public class StatsResult {

    public final String[] labels;

    public final double[] energy;

    public final double[] fatigue;
    public final int[] completed;

    public final double[] completionRate;
    public final int[] priorityCounts;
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