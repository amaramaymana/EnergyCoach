package com.example.energycoach.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "tasks",
        foreignKeys = @ForeignKey(entity = User.class,
                parentColumns = "id",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("userId")})
public class Task {

    public static final int DIFFICULTY_EASY = 1;
    public static final int DIFFICULTY_MEDIUM = 2;
    public static final int DIFFICULTY_HARD = 3;

    public static final int PRIORITY_LOW = 1;
    public static final int PRIORITY_MEDIUM = 2;
    public static final int PRIORITY_HIGH = 3;
    public static final int PRIORITY_URGENT = 4;

    public static final int STATUS_TODO = 0;
    public static final int STATUS_IN_PROGRESS = 1;
    public static final int STATUS_DONE = 2;
    public static final int STATUS_CANCELLED = 3;

    public static final int NO_PREFERRED_TIME = -1;

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long userId;

    @NonNull
    private String title = "";

    @NonNull
    private String description = "";

    /** Durée estimée en minutes. */
    private int duration;

    private int difficulty = DIFFICULTY_MEDIUM;

    private int priority = PRIORITY_MEDIUM;

    /** Date limite en millisecondes, 0 = aucune. */
    private long deadline;

    /** Heure souhaitée en minutes depuis minuit (540 = 09h00), -1 = aucune. */
    private int preferredStartMinutes = NO_PREFERRED_TIME;

    private int status = STATUS_TODO;

    /** Date de réalisation en millisecondes, 0 = non terminée. */
    private long completedAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    @NonNull
    public String getTitle() { return title; }
    public void setTitle(@NonNull String title) { this.title = title; }

    @NonNull
    public String getDescription() { return description; }
    public void setDescription(@NonNull String description) { this.description = description; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public long getDeadline() { return deadline; }
    public void setDeadline(long deadline) { this.deadline = deadline; }

    public int getPreferredStartMinutes() { return preferredStartMinutes; }
    public void setPreferredStartMinutes(int preferredStartMinutes) {
        this.preferredStartMinutes = preferredStartMinutes;
    }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }
}