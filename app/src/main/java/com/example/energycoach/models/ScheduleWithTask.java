package com.example.energycoach.models;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.energycoach.entities.Schedule;
import com.example.energycoach.entities.Task;

public class ScheduleWithTask {

    @Embedded
    public Schedule schedule;

    @Relation(parentColumn = "taskId", entityColumn = "id")
    public Task task;
}