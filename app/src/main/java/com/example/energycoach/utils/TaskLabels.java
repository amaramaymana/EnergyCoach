package com.example.energycoach.utils;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.example.energycoach.R;
import com.example.energycoach.entities.Task;

/** Convertit les valeurs numériques d'une tâche en textes et couleurs. */
public final class TaskLabels {

    private TaskLabels() {
    }

    public static String priority(Context context, int priority) {
        switch (priority) {
            case Task.PRIORITY_LOW:
                return context.getString(R.string.priority_low);
            case Task.PRIORITY_HIGH:
                return context.getString(R.string.priority_high);
            case Task.PRIORITY_URGENT:
                return context.getString(R.string.priority_urgent);
            default:
                return context.getString(R.string.priority_medium);
        }
    }

    public static String difficulty(Context context, int difficulty) {
        switch (difficulty) {
            case Task.DIFFICULTY_EASY:
                return context.getString(R.string.difficulty_easy);
            case Task.DIFFICULTY_HARD:
                return context.getString(R.string.difficulty_hard);
            default:
                return context.getString(R.string.difficulty_medium);
        }
    }

    public static String status(Context context, int status) {
        switch (status) {
            case Task.STATUS_IN_PROGRESS:
                return context.getString(R.string.status_in_progress);
            case Task.STATUS_DONE:
                return context.getString(R.string.status_done);
            case Task.STATUS_CANCELLED:
                return context.getString(R.string.status_cancelled);
            default:
                return context.getString(R.string.status_todo);
        }
    }

    public static int priorityColor(Context context, int priority) {
        switch (priority) {
            case Task.PRIORITY_LOW:
                return ContextCompat.getColor(context, R.color.priority_low);
            case Task.PRIORITY_HIGH:
                return ContextCompat.getColor(context, R.color.priority_high);
            case Task.PRIORITY_URGENT:
                return ContextCompat.getColor(context, R.color.priority_urgent);
            default:
                return ContextCompat.getColor(context, R.color.priority_medium);
        }
    }

    /** Tâche non terminée et non annulée. */
    public static boolean isPending(Task task) {
        return task.getStatus() == Task.STATUS_TODO
                || task.getStatus() == Task.STATUS_IN_PROGRESS;
    }
}