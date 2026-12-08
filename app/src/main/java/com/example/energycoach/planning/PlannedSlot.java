package com.example.energycoach.planning;

import com.example.energycoach.entities.Task;

/** Une tâche placée sur un créneau, avec sa justification. */
public class PlannedSlot {

    private final Task task;
    private final long start;
    private final long end;
    private final double score;
    private final boolean critical;
    private final boolean preferredTimeHonoured;
    private final String explanation;

    public PlannedSlot(Task task, long start, long end, double score, boolean critical,
                       boolean preferredTimeHonoured, String explanation) {
        this.task = task;
        this.start = start;
        this.end = end;
        this.score = score;
        this.critical = critical;
        this.preferredTimeHonoured = preferredTimeHonoured;
        this.explanation = explanation;
    }

    public Task getTask() {
        return task;
    }

    public long getStart() {
        return start;
    }

    public long getEnd() {
        return end;
    }

    public double getScore() {
        return score;
    }

    public boolean isCritical() {
        return critical;
    }

    public boolean isPreferredTimeHonoured() {
        return preferredTimeHonoured;
    }

    public String getExplanation() {
        return explanation;
    }
}