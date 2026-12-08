package com.example.energycoach.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.energycoach.R;
import com.example.energycoach.databinding.FragmentSettingsBinding;
import com.example.energycoach.notifications.NotificationHelper;
import com.example.energycoach.notifications.NotificationPrefs;
import com.example.energycoach.notifications.ReminderScheduler;
import com.example.energycoach.utils.DateHelper;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private NotificationPrefs prefs;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (binding == null) {
                    return;
                }
                refreshPermissionStatus();
                // Refus définitif : Android n'affiche plus la fenêtre, on envoie vers les réglages
                if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                        && !shouldShowRequestPermissionRationale(
                        Manifest.permission.POST_NOTIFICATIONS)) {
                    Toast.makeText(requireContext(), R.string.msg_open_settings,
                            Toast.LENGTH_LONG).show();
                    openSystemNotificationSettings();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = new NotificationPrefs(requireContext());

        // Valeurs initiales d'abord, écouteurs ensuite (sinon ils se déclenchent tout de suite)
        binding.switchTasks.setChecked(prefs.isTaskRemindersEnabled());
        binding.switchDeadlines.setChecked(prefs.isDeadlineAlertsEnabled());
        binding.switchEnergy.setChecked(prefs.isEnergyReminderEnabled());
        binding.switchPlanning.setChecked(prefs.isPlanningEnabled());

        binding.switchTasks.setOnCheckedChangeListener(
                (button, checked) -> prefs.setTaskRemindersEnabled(checked));
        binding.switchDeadlines.setOnCheckedChangeListener(
                (button, checked) -> prefs.setDeadlineAlertsEnabled(checked));
        binding.switchEnergy.setOnCheckedChangeListener(
                (button, checked) -> prefs.setEnergyReminderEnabled(checked));
        binding.switchPlanning.setOnCheckedChangeListener(
                (button, checked) -> prefs.setPlanningEnabled(checked));

        updateEnergyTimeText();
        binding.buttonPickEnergyTime.setOnClickListener(v -> pickEnergyTime());

        binding.buttonPermission.setOnClickListener(v -> requestPermissionOrOpenSettings());

        binding.buttonTestNotification.setOnClickListener(v -> {
            boolean sent = NotificationHelper.show(requireContext(),
                    NotificationHelper.CHANNEL_PLANNING, 9999,
                    getString(R.string.notif_test_title),
                    getString(R.string.notif_test_text),
                    R.id.planningFragment);
            if (!sent) {
                Toast.makeText(requireContext(), R.string.msg_notif_blocked,
                        Toast.LENGTH_SHORT).show();
            }
        });

        binding.buttonCheckNow.setOnClickListener(v -> {
            if (!NotificationHelper.canNotify(requireContext())) {
                Toast.makeText(requireContext(), R.string.msg_notif_blocked,
                        Toast.LENGTH_SHORT).show();
                return;
            }
            ReminderScheduler.checkNow(requireContext());
            Toast.makeText(requireContext(), R.string.msg_check_started,
                    Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // L'utilisateur revient peut-être des réglages système
        if (binding != null) {
            refreshPermissionStatus();
        }
    }

    private void refreshPermissionStatus() {
        boolean enabled = NotificationHelper.canNotify(requireContext());
        binding.textPermissionStatus.setText(
                enabled ? R.string.notif_status_on : R.string.notif_status_off);
        binding.buttonPermission.setVisibility(enabled ? View.GONE : View.VISIBLE);
    }

    private void requestPermissionOrOpenSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            openSystemNotificationSettings();
        }
    }

    private void openSystemNotificationSettings() {
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().getPackageName());
        startActivity(intent);
    }

    private void pickEnergyTime() {
        int minutes = prefs.getEnergyReminderMinutes();
        final MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(minutes / 60)
                .setMinute(minutes % 60)
                .setTitleText(R.string.settings_energy_reminder)
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            prefs.setEnergyReminderMinutes(picker.getHour() * 60 + picker.getMinute());
            if (binding != null) {
                updateEnergyTimeText();
            }
        });
        picker.show(getChildFragmentManager(), "energy_time_picker");
    }

    private void updateEnergyTimeText() {
        binding.textEnergyTime.setText(getString(R.string.settings_energy_time,
                DateHelper.formatMinutes(prefs.getEnergyReminderMinutes())));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}