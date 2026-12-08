package com.example.energycoach.models;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.energycoach.entities.Task;
import com.example.energycoach.models.PriorityCount;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    long insert(Task task);

    @Update
    int update(Task task);

    @Delete
    int delete(Task task);

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    Task findById(long id);

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    LiveData<Task> observeById(long id);

    /** Toutes les tâches de l'utilisateur : échéance la plus proche d'abord, sans échéance en dernier. */
    @Query("SELECT * FROM tasks WHERE userId = :userId "
            + "ORDER BY deadline = 0, deadline ASC, priority DESC")
    LiveData<List<Task>> observeAll(long userId);

    /**
     * Liste filtrée. status = -1 : tous les statuts. priority = 0 : toutes les priorités.
     * query = "" : pas de recherche (sinon recherche dans le titre et la description).
     */
    @Query("SELECT * FROM tasks WHERE userId = :userId "
            + "AND (:status = -1 OR status = :status) "
            + "AND (:priority = 0 OR priority = :priority) "
            + "AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') "
            + "ORDER BY deadline = 0, deadline ASC, priority DESC")
    LiveData<List<Task>> observeFiltered(long userId, String query, int status, int priority);

    /** Tâches « à faire » ou « en cours » : celles que le planning doit placer. */
    @Query("SELECT * FROM tasks WHERE userId = :userId AND status IN (0, 1) "
            + "ORDER BY priority DESC, deadline = 0, deadline ASC")
    List<Task> findPending(long userId);

    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND status = :status")
    LiveData<Integer> observeCountByStatus(long userId, int status);

    @Query("SELECT COUNT(*) FROM tasks WHERE userId = :userId AND status = 2 "
            + "AND completedAt >= :start AND completedAt < :end")
    int countCompletedBetween(long userId, long start, long end);

    @Query("SELECT priority AS priority, COUNT(*) AS count FROM tasks "
            + "WHERE userId = :userId GROUP BY priority ORDER BY priority")
    LiveData<List<PriorityCount>> observePriorityCounts(long userId);
}