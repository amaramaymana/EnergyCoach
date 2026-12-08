package com.example.energycoach.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.energycoach.R;
import com.example.energycoach.databinding.ActivityMainBinding;
import com.example.energycoach.notifications.NotificationHelper;
import com.example.energycoach.notifications.NotificationPrefs;
import com.example.energycoach.notifications.ReminderScheduler;
import com.example.energycoach.utils.SessionManager;
import com.example.energycoach.utils.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    /** Écran (R.id.…) à ouvrir quand l'activité est lancée depuis une notification. */
    public static final String EXTRA_DESTINATION = "extra_destination";

    private ActivityMainBinding binding;
    private NavController navController;
    private AppBarConfiguration appBarConfiguration;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        // Rien à faire : l'état est relu à chaque envoi
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Protection : pas de session, pas d'accès à l'application
        if (!new SessionManager(this).isLoggedIn()) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UiUtils.applySystemBarsPadding(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.navHostFragment);
        if (navHostFragment == null) {
            return;
        }
        navController = navHostFragment.getNavController();

        final Set<Integer> topLevelIds = new HashSet<>(Arrays.asList(
                R.id.dashboardFragment,
                R.id.tasksFragment,
                R.id.energyJournalFragment,
                R.id.planningFragment,
                R.id.profileFragment));

        appBarConfiguration = new AppBarConfiguration.Builder(topLevelIds).build();
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        navController.addOnDestinationChangedListener((controller, destination, arguments) ->
                binding.bottomNavigation.setVisibility(
                        topLevelIds.contains(destination.getId()) ? View.VISIBLE : View.GONE));

        // Notifications
        NotificationHelper.createChannels(this);
        ReminderScheduler.schedule(this);
        if (savedInstanceState == null) {
            openDestinationFromIntent();
            askNotificationPermissionOnce();
        }
    }

    /** Ouvre l'écran demandé par une notification, s'il y en a un. */
    private void openDestinationFromIntent() {
        final int destination = getIntent().getIntExtra(EXTRA_DESTINATION, 0);
        if (destination == 0) {
            return;
        }
        binding.getRoot().post(() -> {
            try {
                navController.navigate(destination);
            } catch (IllegalArgumentException ignored) {
                // Destination inconnue : on reste sur l'accueil
            }
        });
    }

    /** Android 13+ : explique puis demande la permission, une seule fois. */
    private void askNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationPrefs prefs = new NotificationPrefs(this);
        if (prefs.hasAskedPermission()) {
            return;
        }
        prefs.setAskedPermission();
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.notif_permission_title)
                .setMessage(R.string.notif_permission_message)
                .setNegativeButton(R.string.notif_permission_later, null)
                .setPositiveButton(R.string.notif_permission_allow, (dialog, which) ->
                        notificationPermissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS))
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        return (navController != null
                && NavigationUI.navigateUp(navController, appBarConfiguration))
                || super.onSupportNavigateUp();
    }
}