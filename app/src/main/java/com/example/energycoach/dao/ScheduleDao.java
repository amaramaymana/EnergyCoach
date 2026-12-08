package com.example.energycoach.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.energycoach.entities.Schedule;
import com.example.energycoach.models.ScheduleWithTask;

import java.util.List;

@Dao
public interface ScheduleDao {

    @Insert
    long insert(Schedule schedule);

    @Update
    int update(Schedule schedule);

    @Delete
    int delete(Schedule schedule);

    @Query("SELECT * FROM schedules WHERE id = :id LIMIT 1")
    Schedule findById(long id);

    @Transaction
    @Query("SELECT * FROM schedules WHERE date = :date AND status != 2 "
            + "AND taskId IN (SELECT id FROM tasks WHERE userId = :userId) "
            + "ORDER BY startTime ASC")
    LiveData<List<ScheduleWithTask>> observeForDay(long userId, long date);

    @Transaction
    @Query("SELECT * FROM schedules WHERE date = :date AND status != 2 "
            + "AND taskId IN (SELECT id FROM tasks WHERE userId = :userId) "
            + "ORDER BY startTime ASC")
    List<ScheduleWithTask> findForDay(long userId, long date);

    /** Créneaux non annulés qui chevauchent [start, end[. Deux créneaux qui se touchent ne se chevauchent pas. */
    @Query("SELECT * FROM schedules WHERE status != 2 "
            + "AND startTime < :end AND endTime > :start "
            + "AND taskId IN (SELECT id FROM tasks WHERE userId = :userId)")
    List<Schedule> findOverlapping(long userId, long start, long end);

    @Query("DELETE FROM schedules WHERE taskId = :taskId AND status = 0")
    int deletePlannedForTask(long taskId);
}