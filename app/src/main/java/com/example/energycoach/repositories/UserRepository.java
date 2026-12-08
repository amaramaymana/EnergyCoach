package com.example.energycoach.repositories;

import android.app.Application;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.StringRes;

import com.example.energycoach.R;
import com.example.energycoach.dao.UserDao;
import com.example.energycoach.database.AppDatabase;
import com.example.energycoach.entities.User;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.utils.PasswordHasher;

import java.util.Locale;

public class UserRepository {

    private final Application application;
    private final UserDao userDao;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public UserRepository(Application application) {
        this.application = application;
        this.userDao = AppDatabase.getInstance(application).userDao();
    }

    public void register(String name, String email, String password,
                         RepositoryCallback<User> callback) {
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                String cleanEmail = normalizeEmail(email);
                if (userDao.findByEmail(cleanEmail) != null) {
                    postError(callback, R.string.error_email_taken);
                    return;
                }
                User user = new User();
                user.setName(name.trim());
                user.setEmail(cleanEmail);
                user.setPasswordHash(PasswordHasher.hash(password));
                user.setCreatedAt(System.currentTimeMillis());
                long id = userDao.insert(user);
                user.setId(id);
                postSuccess(callback, user);
            } catch (SQLiteConstraintException e) {
                postError(callback, R.string.error_email_taken);
            } catch (Exception e) {
                postError(callback, R.string.error_generic);
            }
        });
    }

    public void login(String email, String password, RepositoryCallback<User> callback) {
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                User user = userDao.findByEmail(normalizeEmail(email));
                if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
                    // Même message dans les deux cas : on ne révèle pas si l'e-mail existe
                    postError(callback, R.string.error_invalid_credentials);
                    return;
                }
                postSuccess(callback, user);
            } catch (Exception e) {
                postError(callback, R.string.error_generic);
            }
        });
    }

    /** Retourne l'utilisateur, ou null dans onSuccess s'il n'existe plus. */
    public void getUserById(long id, RepositoryCallback<User> callback) {
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                postSuccess(callback, userDao.findById(id));
            } catch (Exception e) {
                postError(callback, R.string.error_generic);
            }
        });
    }

    public void updateProfile(long userId, String name, String email,
                              RepositoryCallback<User> callback) {
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                User user = userDao.findById(userId);
                if (user == null) {
                    postError(callback, R.string.error_user_not_found);
                    return;
                }
                String cleanEmail = normalizeEmail(email);
                User other = userDao.findByEmail(cleanEmail);
                if (other != null && other.getId() != userId) {
                    postError(callback, R.string.error_email_taken);
                    return;
                }
                user.setName(name.trim());
                user.setEmail(cleanEmail);
                userDao.update(user);
                postSuccess(callback, user);
            } catch (SQLiteConstraintException e) {
                postError(callback, R.string.error_email_taken);
            } catch (Exception e) {
                postError(callback, R.string.error_generic);
            }
        });
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private <T> void postSuccess(RepositoryCallback<T> callback, T result) {
        mainHandler.post(() -> callback.onSuccess(result));
    }

    private <T> void postError(RepositoryCallback<T> callback, @StringRes int messageRes) {
        String message = application.getString(messageRes);
        mainHandler.post(() -> callback.onError(message));
    }
}