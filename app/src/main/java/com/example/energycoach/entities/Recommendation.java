package com.example.energycoach.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "recommendations",
        foreignKeys = @ForeignKey(entity = Task.class,
                parentColumns = "id",
                childColumns = "taskId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("taskId")})
public class Recommendation {

    public static final int PENDING = 0;
    public static final int ACCEPTED = 1;
    public static final int REFUSED = -1;

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long taskId;

    private long suggestedStart;

    private long suggestedEnd;

    @NonNull
    private String explanation = "";

    private int accepted = PENDING;

    /** Énergie (1 à 5) prise en compte, 0 si aucun journal. */
    private int energyLevelUsed;

    private long createdAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getTaskId() { return taskId; }
    public void setTaskId(long taskId) { this.taskId = taskId; }

    public long getSuggestedStart() { return suggestedStart; }
    public void setSuggestedStart(long suggestedStart) { this.suggestedStart = suggestedStart; }

    public long getSuggestedEnd() { return suggestedEnd; }
    public void setSuggestedEnd(long suggestedEnd) { this.suggestedEnd = suggestedEnd; }

    @NonNull
    public String getExplanation() { return explanation; }
    public void setExplanation(@NonNull String explanation) { this.explanation = explanation; }

    public int getAccepted() { return accepted; }
    public void setAccepted(int accepted) { this.accepted = accepted; }

    public int getEnergyLevelUsed() { return energyLevelUsed; }
    public void setEnergyLevelUsed(int energyLevelUsed) { this.energyLevelUsed = energyLevelUsed; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}