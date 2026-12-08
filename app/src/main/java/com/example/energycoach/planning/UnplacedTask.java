package com.example.energycoach.planning;

import com.example.energycoach.entities.Task;

/** Une tâche que le planning n'a pas pu ou pas voulu placer, avec la raison. */
public class UnplacedTask {

    public enum Reason {
        LOW_ENERGY,
        TOO_LONG,
        NO_ROOM,
        NO_ROOM_BEFORE_DEADLINE
    }

    private final Task task;
    private final Reason reason;

    public UnplacedTask(Task task, Reason reason) {
        this.task = task;
        this.reason = reason;
    }

    public Task getTask() {
        return task;
    }

    public Reason getReason() {
        return reason;
    }
}