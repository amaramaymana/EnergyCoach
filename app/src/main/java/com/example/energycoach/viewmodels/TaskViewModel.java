package com.example.energycoach.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.energycoach.entities.Task;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.models.TaskFilter;
import com.example.energycoach.repositories.TaskRepository;
import com.example.energycoach.utils.SessionManager;

import java.util.List;

public class TaskViewModel extends AndroidViewModel {

    private final TaskRepository repository;
    private final long userId;
    private final MutableLiveData<TaskFilter> filter = new MutableLiveData<>(TaskFilter.none());
    private final LiveData<List<Task>> tasks;
    private final LiveData<List<Task>> allTasks;

    public TaskViewModel(@NonNull Application application) {
        super(application);
        repository = new TaskRepository(application);
        userId = new SessionManager(application).getUserId();

        tasks = Transformations.switchMap(filter, f ->
                repository.observeFiltered(userId, f.getQuery(), f.getStatus(), f.getPriority()));
        allTasks = repository.observeAll(userId);
    }

    /** Tâches correspondant aux filtres et à la recherche. */
    public LiveData<List<Task>> getTasks() {
        return tasks;
    }

    /** Toutes les tâches de l'utilisateur (Dashboard). */
    public LiveData<List<Task>> getAllTasks() {
        return allTasks;
    }

    public LiveData<Task> getTask(long taskId) {
        return repository.observeById(taskId);
    }

    public TaskFilter getFilter() {
        TaskFilter current = filter.getValue();
        return current == null ? TaskFilter.none() : current;
    }

    public void setQuery(String query) {
        TaskFilter current = getFilter();
        String clean = query == null ? "" : query;
        if (!clean.equals(current.getQuery())) {
            filter.setValue(current.withQuery(clean));
        }
    }

    public void setStatusFilter(int status) {
        TaskFilter current = getFilter();
        if (status != current.getStatus()) {
            filter.setValue(current.withStatus(status));
        }
    }

    public void setPriorityFilter(int priority) {
        TaskFilter current = getFilter();
        if (priority != current.getPriority()) {
            filter.setValue(current.withPriority(priority));
        }
    }

    public void createTask(Task task, RepositoryCallback<Long> callback) {
        task.setUserId(userId);
        repository.insert(task, callback);
    }

    public void updateTask(Task task, RepositoryCallback<Boolean> callback) {
        repository.update(task, callback);
    }

    public void deleteTask(Task task, RepositoryCallback<Boolean> callback) {
        repository.delete(task, callback);
    }

    /** Callback facultatif : l'écran se met à jour tout seul via LiveData. */
    public void setStatus(long taskId, int status, RepositoryCallback<Boolean> callback) {
        repository.updateStatus(taskId, status, callback);
    }
}