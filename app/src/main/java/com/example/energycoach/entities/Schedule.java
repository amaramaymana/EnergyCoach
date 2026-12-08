package com.example.energycoach.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "schedules",
        foreignKeys = @ForeignKey(entity = Task.class,
                parentColumns = "id",
                childColumns = "taskId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("taskId"), @Index("date")})
public class Schedule {

    public static final int STATUS_PLANNED = 0;
    public static final int STATUS_DONE = 1;
    public static final int STATUS_CANCELLED = 2;

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long taskId;

    /** Jour du créneau : millisecondes à minuit. */
    private long date;

    private long startTime;

    private long endTime;

    private int status = STATUS_PLANNED;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getTaskId() { return taskId; }
    public void setTaskId(long taskId) { this.taskId = taskId; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
}