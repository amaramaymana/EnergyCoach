package com.example.energycoach.interfaces;

/**
 * Callback appelé sur le thread principal à la fin d'une opération de repository.
 */
public interface RepositoryCallback<T> {

    void onSuccess(T result);

    void onError(String message);
}