package com.example.energycoach.planning;

import com.example.energycoach.entities.Task;
import com.example.energycoach.utils.DateHelper;

public final class TaskScorer {

    private static final double MS_PER_DAY = 86_400_000.0;

    private TaskScorer() {
    }

    public static double requiredEnergy(int difficulty) {
        if (difficulty == Task.DIFFICULTY_EASY) {
            return 1.0;
        } else if (difficulty == Task.DIFFICULTY_HARD) {
            return 4.0;
        }
        return 3.0;
    }

    public static int daysUntilDeadline(Task task, long dayStart) {
        if (task.getDeadline() <= 0) {
            return Integer.MAX_VALUE;
        }
        long deadlineDay = DateHelper.startOfDay(task.getDeadline());
        return (int) Math.round((deadlineDay - dayStart) / MS_PER_DAY);
    }

    public static boolean isCritical(Task task, long dayStart) {
        if (task.getPriority() == Task.PRIORITY_URGENT) {
            return true;
        }
        return task.getDeadline() > 0 && daysUntilDeadline(task, dayStart) <= 0;
    }

    static double priorityPoints(int priority) {
        if (priority == Task.PRIORITY_LOW) {
            return 10;
        } else if (priority == Task.PRIORITY_HIGH) {
            return 35;
        } else if (priority == Task.PRIORITY_URGENT) {
            return 60;
        }
        return 20;
    }

    static double deadlinePoints(Task task, long dayStart) {
        if (task.getDeadline() <= 0) {
            return 0;
        }
        int days = daysUntilDeadline(task, dayStart);
        if (days < 0) {
            return 40;
        } else if (days == 0) {
            return 30;
        } else if (days == 1) {
            return 20;
        } else if (days <= 3) {
            return 10;
        }
        return 0;
    }

    static double energyFit(Task task, EnergyState state) {
        if (!state.hasData()) {
            return 0.5;
        }
        double gap = requiredEnergy(task.getDifficulty()) - state.getEffective();
        if (gap <= 0) {
            return 1.0;
        }
        return Math.max(0.0, 1.0 - gap / 3.0);
    }

    public static double score(Task task, EnergyState state, long dayStart) {
        double score = priorityPoints(task.getPriority())
                + deadlinePoints(task, dayStart)
                + 30.0 * energyFit(task, state);
        if (state.hasData() && state.getEffective() >= 4.0
                && task.getDifficulty() == Task.DIFFICULTY_HARD) {
            score += 10;
        }
        return score;
    }
}