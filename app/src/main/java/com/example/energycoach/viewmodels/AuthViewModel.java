package com.example.energycoach.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.energycoach.entities.User;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.models.AuthResult;
import com.example.energycoach.repositories.UserRepository;
import com.example.energycoach.utils.SessionManager;

public class AuthViewModel extends AndroidViewModel {

    private final UserRepository repository;
    private final SessionManager sessionManager;

    private final MutableLiveData<AuthResult> authResult = new MutableLiveData<>();
    private final MutableLiveData<AuthResult> profileResult = new MutableLiveData<>();
    private final MutableLiveData<User> currentUser = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
        sessionManager = new SessionManager(application);
    }

    public LiveData<AuthResult> getAuthResult() {
        return authResult;
    }

    public LiveData<AuthResult> getProfileResult() {
        return profileResult;
    }

    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    /** À appeler après avoir traité le résultat, pour ne pas le rejouer à la rotation. */
    public void clearAuthResult() {
        authResult.setValue(null);
    }

    public void clearProfileResult() {
        profileResult.setValue(null);
    }

    public void register(String name, String email, String password) {
        repository.register(name, email, password, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User user) {
                sessionManager.saveSession(user.getId());
                currentUser.setValue(user);
                authResult.setValue(AuthResult.success(user));
            }

            @Override
            public void onError(String message) {
                authResult.setValue(AuthResult.failure(message));
            }
        });
    }

    public void login(String email, String password) {
        repository.login(email, password, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User user) {
                sessionManager.saveSession(user.getId());
                currentUser.setValue(user);
                authResult.setValue(AuthResult.success(user));
            }

            @Override
            public void onError(String message) {
                authResult.setValue(AuthResult.failure(message));
            }
        });
    }

    /** Charge l'utilisateur connecté (une seule fois par ViewModel). */
    public void loadCurrentUser() {
        if (currentUser.getValue() != null) {
            return;
        }
        long userId = sessionManager.getUserId();
        if (!sessionManager.isLoggedIn()) {
            return;
        }
        repository.getUserById(userId, new RepositoryCallback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user != null) {
                    currentUser.setValue(user);
                }
            }

            @Override
            public void onError(String message) {
                // Pas de plantage : l'écran reste simplement sans données
            }
        });
    }

    public void updateProfile(String name, String email) {
        repository.updateProfile(sessionManager.getUserId(), name, email,
                new RepositoryCallback<User>() {
                    @Override
                    public void onSuccess(User user) {
                        currentUser.setValue(user);
                        profileResult.setValue(AuthResult.success(user));
                    }

                    @Override
                    public void onError(String message) {
                        profileResult.setValue(AuthResult.failure(message));
                    }
                });
    }

    public void logout() {
        sessionManager.clear();
        currentUser.setValue(null);
    }
}