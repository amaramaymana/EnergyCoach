package com.example.energycoach.interfaces;

public interface RepositoryCallback<T> {

    void onSuccess(T result);

    void onError(String message);
}