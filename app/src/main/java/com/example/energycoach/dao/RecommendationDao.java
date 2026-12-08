package com.example.energycoach.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.energycoach.entities.Recommendation;
import com.example.energycoach.models.RecommendationWithTask;

import java.util.List;

@Dao
public interface RecommendationDao {

    @Insert
    long insert(Recommendation recommendation);

    @Insert
    List<Long> insertAll(List<Recommendation> recommendations);

    @Update
    int update(Recommendation recommendation);

    @Delete
    int delete(Recommendation recommendation);

    @Query("SELECT * FROM recommendations WHERE id = :id LIMIT 1")
    Recommendation findById(long id);

    /** Propositions en attente dont la tâche est encore à faire ou en cours. */
    @Transaction
    @Query("SELECT * FROM recommendations WHERE accepted = 0 "
            + "AND taskId IN (SELECT id FROM tasks WHERE userId = :userId AND status IN (0, 1)) "
            + "ORDER BY suggestedStart ASC")
    LiveData<List<RecommendationWithTask>> observePending(long userId);

    @Query("SELECT * FROM recommendations WHERE accepted = 0 "
            + "AND taskId IN (SELECT id FROM tasks WHERE userId = :userId AND status IN (0, 1)) "
            + "ORDER BY suggestedStart ASC")
    List<Recommendation> findPending(long userId);

    @Query("DELETE FROM recommendations WHERE accepted = 0 "
            + "AND taskId IN (SELECT id FROM tasks WHERE userId = :userId)")
    int deletePending(long userId);
}