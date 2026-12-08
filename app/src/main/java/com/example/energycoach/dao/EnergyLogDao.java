package com.example.energycoach.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.energycoach.entities.EnergyLog;

import java.util.List;

@Dao
public interface EnergyLogDao {

    @Insert
    long insert(EnergyLog log);

    @Update
    int update(EnergyLog log);

    @Delete
    int delete(EnergyLog log);

    @Query("SELECT * FROM energy_logs WHERE id = :id LIMIT 1")
    EnergyLog findById(long id);

    @Query("SELECT * FROM energy_logs WHERE userId = :userId ORDER BY dateTime DESC")
    LiveData<List<EnergyLog>> observeAll(long userId);

    @Query("SELECT * FROM energy_logs WHERE userId = :userId ORDER BY dateTime DESC LIMIT 1")
    LiveData<EnergyLog> observeLatest(long userId);

    @Query("SELECT * FROM energy_logs WHERE userId = :userId ORDER BY dateTime DESC LIMIT 1")
    EnergyLog findLatest(long userId);

    @Query("SELECT * FROM energy_logs WHERE userId = :userId "
            + "AND dateTime >= :start AND dateTime < :end ORDER BY dateTime ASC")
    LiveData<List<EnergyLog>> observeBetween(long userId, long start, long end);

    @Query("SELECT * FROM energy_logs WHERE userId = :userId "
            + "AND dateTime >= :start AND dateTime < :end ORDER BY dateTime ASC")
    List<EnergyLog> findBetween(long userId, long start, long end);

    @Query("SELECT COUNT(*) FROM energy_logs WHERE userId = :userId")
    int count(long userId);

    @Query("SELECT AVG(sleepDuration) FROM energy_logs WHERE userId = :userId "
            + "AND dateTime >= :start AND dateTime < :end")
    LiveData<Double> observeAverageSleep(long userId, long start, long end);
}