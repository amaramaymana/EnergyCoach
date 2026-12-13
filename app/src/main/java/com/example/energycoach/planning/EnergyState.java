package com.example.energycoach.planning;

import com.example.energycoach.entities.EnergyLog;

public class EnergyState {

    public enum Status {
        OK,
        NONE,
        STALE
    }

    private static final double NEUTRAL = 3.0;

    private final Status status;
    private final int energy;
    private final int fatigue;
    private final double effective;

    private EnergyState(Status status, int energy, int fatigue, double effective) {
        this.status = status;
        this.energy = energy;
        this.fatigue = fatigue;
        this.effective = effective;
    }

    public static EnergyState from(EnergyLog log, long now) {
        if (log == null) {
            return new EnergyState(Status.NONE, 0, 0, NEUTRAL);
        }
        long maxAgeMs = PlanningConfig.STALE_HOURS * 3_600_000L;
        if (now - log.getDateTime() > maxAgeMs) {
            return new EnergyState(Status.STALE, log.getEnergyLevel(), log.getFatigueLevel(), NEUTRAL);
        }
        double effective = log.getEnergyLevel() - 0.5 * (log.getFatigueLevel() - 3);
        effective = Math.max(1.0, Math.min(5.0, effective));
        return new EnergyState(Status.OK, log.getEnergyLevel(), log.getFatigueLevel(), effective);
    }

    public Status getStatus() {
        return status;
    }

    public boolean hasData() {
        return status == Status.OK;
    }

    public int getEnergy() {
        return energy;
    }

    public int getFatigue() {
        return fatigue;
    }

    public double getEffective() {
        return effective;
    }
}