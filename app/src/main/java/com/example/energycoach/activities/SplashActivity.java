package com.example.energycoach.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.energycoach.R;
import com.example.energycoach.entities.User;
import com.example.energycoach.interfaces.RepositoryCallback;
import com.example.energycoach.repositories.UserRepository;
import com.example.energycoach.utils.SessionManager;
import com.example.energycoach.utils.UiUtils;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable routeUser = this::routeUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        UiUtils.applySystemBarsPadding(findViewById(R.id.root));

        View logo = findViewById(R.id.logoContainer);
        View name = findViewById(R.id.textAppName);
        View tagline = findViewById(R.id.textTagline);

        logo.setScaleX(0.6f);
        logo.setScaleY(0.6f);
        name.setTranslationY(30f);
        tagline.setTranslationY(30f);

        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(700).start();
        name.animate().alpha(1f).translationY(0f).setStartDelay(300).setDuration(600).start();
        tagline.animate().alpha(1f).translationY(0f).setStartDelay(500).setDuration(600).start();

        handler.postDelayed(routeUser, SPLASH_DELAY_MS);
    }

    /** Envoie vers l'application si une session valide existe, sinon vers la connexion. */
    private void routeUser() {
        final SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            goTo(LoginActivity.class);
            return;
        }
        new UserRepository(getApplication()).getUserById(session.getUserId(),
                new RepositoryCallback<User>() {
                    @Override
                    public void onSuccess(User user) {
                        if (user == null) {
                            session.clear(); // compte disparu : session invalide
                            goTo(LoginActivity.class);
                        } else {
                            goTo(MainActivity.class);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        session.clear();
                        goTo(LoginActivity.class);
                    }
                });
    }

    private void goTo(Class<?> target) {
        if (isFinishing()) {
            return;
        }
        startActivity(new Intent(this, target));
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(routeUser);
        super.onDestroy();
    }
}