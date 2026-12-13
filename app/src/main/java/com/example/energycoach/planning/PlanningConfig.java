package com.example.energycoach.planning;

public final class PlanningConfig {

    private PlanningConfig() {
    }

    public static final int WINDOW_START_MIN = 8 * 60;

    public static final int WINDOW_END_MIN = 20 * 60;

    public static final int GRID_MIN = 15;

    public static final int BREAK_MIN = 10;

    public static final int MIN_REMAINING_MIN = 15;

    public static final int STALE_HOURS = 12;

    public static final int MIN_TASK_MIN = 5;
}