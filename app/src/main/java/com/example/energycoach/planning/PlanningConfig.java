package com.example.energycoach.planning;

/** Paramètres de l'algorithme de planification. */
public final class PlanningConfig {

    private PlanningConfig() {
    }

    /** Début de la plage planifiable : 08h00 (minutes depuis minuit). */
    public static final int WINDOW_START_MIN = 8 * 60;

    /** Fin de la plage planifiable : 20h00. */
    public static final int WINDOW_END_MIN = 20 * 60;

    /** Les créneaux commencent sur une grille de 15 minutes. */
    public static final int GRID_MIN = 15;

    /** Pause laissée avant et après chaque créneau. */
    public static final int BREAK_MIN = 10;

    /** En dessous de ce temps restant avant la fin de plage, on planifie le lendemain. */
    public static final int MIN_REMAINING_MIN = 15;

    /** Une saisie énergétique plus ancienne que cela n'est pas utilisée. */
    public static final int STALE_HOURS = 12;

    /** Durée minimale prise en compte pour une tâche. */
    public static final int MIN_TASK_MIN = 5;
}