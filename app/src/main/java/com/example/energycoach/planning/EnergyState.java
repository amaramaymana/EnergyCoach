package com.example.energycoach.planning;

import com.example.energycoach.entities.EnergyLog;

/** Situation énergétique déclarée par l'utilisateur au moment de la planification. */
public class EnergyState {

    public enum Status {
        /** Saisie récente : valeurs utilisées. */
        OK,
        /** Aucune saisie. */
        NONE,
        /** Dernière saisie trop ancienne : ignorée. */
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

    /** Vrai si une saisie récente est utilisable. */
    public boolean hasData() {
        return status == Status.OK;
    }

    /** Énergie déclarée (1 à 5), 0 si aucune saisie. */
    public int getEnergy() {
        return energy;
    }

    /** Fatigue déclarée (1 à 5), 0 si aucune saisie. */
    public int getFatigue() {
        return fatigue;
    }

    /** Énergie corrigée par la fatigue, de 1 à 5 (3 si pas de données). */
    public double getEffective() {
        return effective;
    }
}