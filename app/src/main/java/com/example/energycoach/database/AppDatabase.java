package com.example.energycoach.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.energycoach.dao.EnergyLogDao;
import com.example.energycoach.dao.RecommendationDao;
import com.example.energycoach.dao.ScheduleDao;
import com.example.energycoach.dao.TaskDao;
import com.example.energycoach.dao.UserDao;
import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.entities.Recommendation;
import com.example.energycoach.entities.Schedule;
import com.example.energycoach.entities.Task;
import com.example.energycoach.entities.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                User.class,
                Task.class,
                EnergyLog.class,
                Schedule.class,
                Recommendation.class
        },
        version = 2,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(4);

    private static volatile AppDatabase instance;

    public abstract UserDao userDao();

    public abstract TaskDao taskDao();

    public abstract EnergyLogDao energyLogDao();

    public abstract ScheduleDao scheduleDao();

    public abstract RecommendationDao recommendationDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "energycoach.db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}