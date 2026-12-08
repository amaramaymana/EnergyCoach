package com.example.energycoach.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "energy_logs",
        foreignKeys = @ForeignKey(entity = User.class,
                parentColumns = "id",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("userId"), @Index("dateTime")})
public class EnergyLog {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long userId;

    /** Date et heure de saisie, en millisecondes. */
    private long dateTime;

    /** Énergie de 1 à 5. */
    private int energyLevel;

    /** Fatigue de 1 à 5. */
    private int fatigueLevel;

    /** Sommeil en heures (ex. 7.5). */
    private double sleepDuration;

    /** Qualité du sommeil de 1 à 5. */
    private int sleepQuality;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public long getDateTime() { return dateTime; }
    public void setDateTime(long dateTime) { this.dateTime = dateTime; }

    public int getEnergyLevel() { return energyLevel; }
    public void setEnergyLevel(int energyLevel) { this.energyLevel = energyLevel; }

    public int getFatigueLevel() { return fatigueLevel; }
    public void setFatigueLevel(int fatigueLevel) { this.fatigueLevel = fatigueLevel; }

    public double getSleepDuration() { return sleepDuration; }
    public void setSleepDuration(double sleepDuration) { this.sleepDuration = sleepDuration; }

    public int getSleepQuality() { return sleepQuality; }
    public void setSleepQuality(int sleepQuality) { this.sleepQuality = sleepQuality; }
}