package com.example.energycoach.models;

/** Filtres de la liste des tâches (objet immuable). */
public class TaskFilter {

    public static final int ALL_STATUSES = -1;
    public static final int ALL_PRIORITIES = 0;

    private final String query;
    private final int status;
    private final int priority;

    public TaskFilter(String query, int status, int priority) {
        this.query = query == null ? "" : query;
        this.status = status;
        this.priority = priority;
    }

    public static TaskFilter none() {
        return new TaskFilter("", ALL_STATUSES, ALL_PRIORITIES);
    }

    public String getQuery() {
        return query;
    }

    public int getStatus() {
        return status;
    }

    public int getPriority() {
        return priority;
    }

    public TaskFilter withQuery(String newQuery) {
        return new TaskFilter(newQuery, status, priority);
    }

    public TaskFilter withStatus(int newStatus) {
        return new TaskFilter(query, newStatus, priority);
    }

    public TaskFilter withPriority(int newPriority) {
        return new TaskFilter(query, status, newPriority);
    }
}