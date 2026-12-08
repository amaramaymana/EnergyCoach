package com.example.energycoach.models;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.energycoach.entities.Recommendation;
import com.example.energycoach.entities.Task;

public class RecommendationWithTask {

    @Embedded
    public Recommendation recommendation;

    @Relation(parentColumn = "taskId", entityColumn = "id")
    public Task task;
}