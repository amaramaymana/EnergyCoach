package com.example.energycoach.ml;

/** Résultat d'une demande d'estimation. */
public class MlResult {

    public enum Status {
        AVAILABLE,
        INSUFFICIENT_DATA,
        UNREACHABLE,
        ERROR
    }

    private final Status status;
    private final double estimate;
    private final double mae;
    private final int samples;
    private final boolean betterThanAverage;
    private final int required;
    private final int current;

    private MlResult(Status status, double estimate, double mae, int samples,
                     boolean betterThanAverage, int required, int current) {
        this.status = status;
        this.estimate = estimate;
        this.mae = mae;
        this.samples = samples;
        this.betterThanAverage = betterThanAverage;
        this.required = required;
        this.current = current;
    }

    public static MlResult available(double estimate, double mae, int samples,
                                     boolean betterThanAverage) {
        return new MlResult(Status.AVAILABLE, estimate, mae, samples, betterThanAverage, 0, 0);
    }

    public static MlResult insufficient(int required, int current) {
        return new MlResult(Status.INSUFFICIENT_DATA, Double.NaN, Double.NaN, 0, false,
                required, current);
    }

    public static MlResult unreachable() {
        return new MlResult(Status.UNREACHABLE, Double.NaN, Double.NaN, 0, false, 0, 0);
    }

    public static MlResult error() {
        return new MlResult(Status.ERROR, Double.NaN, Double.NaN, 0, false, 0, 0);
    }

    public Status getStatus() {
        return status;
    }

    public double getEstimate() {
        return estimate;
    }

    /** Écart moyen constaté, NaN s'il est inconnu. */
    public double getMae() {
        return mae;
    }

    public int getSamples() {
        return samples;
    }

    public boolean isBetterThanAverage() {
        return betterThanAverage;
    }

    public int getRequired() {
        return required;
    }

    public int getCurrent() {
        return current;
    }
}