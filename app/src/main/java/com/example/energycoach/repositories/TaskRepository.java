package com.example.energycoach.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.energycoach.dao.TaskDao;
import com.example.energycoach.entities.Task;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.models.PriorityCount;

import java.util.List;

public class TaskRepository extends BaseRepository {

    private final TaskDao taskDao;

    public TaskRepository(Application application) {
        super(application);
        taskDao = database.taskDao();
    }

    public LiveData<List<Task>> observeAll(long userId) {
        return taskDao.observeAll(userId);
    }

    public LiveData<List<Task>> observeFiltered(long userId, String query, int status, int priority) {
        String safeQuery = query == null ? "" : query.trim();
        return taskDao.observeFiltered(userId, safeQuery, status, priority);
    }

    public LiveData<Task> observeById(long id) {
        return taskDao.observeById(id);
    }

    public LiveData<Integer> observeCountByStatus(long userId, int status) {
        return taskDao.observeCountByStatus(userId, status);
    }

    public LiveData<List<PriorityCount>> observePriorityCounts(long userId) {
        return taskDao.observePriorityCounts(userId);
    }

    public void insert(Task task, RepositoryCallback<Long> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, taskDao.insert(task));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void update(Task task, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, taskDao.update(task) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void delete(Task task, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, taskDao.delete(task) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void updateStatus(long taskId, int status, RepositoryCallback<Boolean> callback) {
        runAsync(() -> {
            try {
                Task task = taskDao.findById(taskId);
                if (task == null) {
                    postError(callback);
                    return;
                }
                task.setStatus(status);
                task.setCompletedAt(status == Task.STATUS_DONE ? System.currentTimeMillis() : 0L);
                postSuccess(callback, taskDao.update(task) > 0);
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void findPending(long userId, RepositoryCallback<List<Task>> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, taskDao.findPending(userId));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }

    public void countCompletedBetween(long userId, long start, long end,
                                      RepositoryCallback<Integer> callback) {
        runAsync(() -> {
            try {
                postSuccess(callback, taskDao.countCompletedBetween(userId, start, end));
            } catch (Exception e) {
                postError(callback);
            }
        });
    }
}