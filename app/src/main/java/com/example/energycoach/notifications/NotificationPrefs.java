package com.example.energycoach.notifications;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

/** Préférences de notification et mémoire des notifications déjà envoyées. */
public class NotificationPrefs {

    private static final String PREFS = "energycoach_notifications";
    private static final String SENT_PREFS = "energycoach_notifications_sent";

    private static final String KEY_TASKS = "enabled_tasks";
    private static final String KEY_DEADLINES = "enabled_deadlines";
    private static final String KEY_ENERGY = "enabled_energy";
    private static final String KEY_PLANNING = "enabled_planning";
    private static final String KEY_ENERGY_MINUTES = "energy_reminder_minutes";
    private static final String KEY_ASKED = "permission_asked";

    public static final int DEFAULT_ENERGY_MINUTES = 9 * 60;
    private static final long KEEP_SENT_MS = 3L * 24 * 3_600_000L;

    private final SharedPreferences prefs;
    private final SharedPreferences sentPrefs;

    public NotificationPrefs(Context context) {
        Context app = context.getApplicationContext();
        prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sentPrefs = app.getSharedPreferences(SENT_PREFS, Context.MODE_PRIVATE);
    }

    public boolean isTaskRemindersEnabled() {
        return prefs.getBoolean(KEY_TASKS, true);
    }

    public void setTaskRemindersEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_TASKS, enabled).apply();
    }

    public boolean isDeadlineAlertsEnabled() {
        return prefs.getBoolean(KEY_DEADLINES, true);
    }

    public void setDeadlineAlertsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DEADLINES, enabled).apply();
    }

    public boolean isEnergyReminderEnabled() {
        return prefs.getBoolean(KEY_ENERGY, true);
    }

    public void setEnergyReminderEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ENERGY, enabled).apply();
    }

    public boolean isPlanningEnabled() {
        return prefs.getBoolean(KEY_PLANNING, true);
    }

    public void setPlanningEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_PLANNING, enabled).apply();
    }

    public int getEnergyReminderMinutes() {
        return prefs.getInt(KEY_ENERGY_MINUTES, DEFAULT_ENERGY_MINUTES);
    }

    public void setEnergyReminderMinutes(int minutes) {
        prefs.edit().putInt(KEY_ENERGY_MINUTES, minutes).apply();
    }

    public boolean hasAskedPermission() {
        return prefs.getBoolean(KEY_ASKED, false);
    }

    public void setAskedPermission() {
        prefs.edit().putBoolean(KEY_ASKED, true).apply();
    }

    // ----- Mémoire anti-doublon -----

    public boolean wasSent(String key) {
        return sentPrefs.contains(key);
    }

    public void markSent(String key, long now) {
        sentPrefs.edit().putLong(key, now).apply();
    }

    /** Oublie les notifications envoyées il y a plus de 3 jours. */
    public void pruneSent(long now) {
        SharedPreferences.Editor editor = sentPrefs.edit();
        boolean changed = false;
        for (Map.Entry<String, ?> entry : sentPrefs.getAll().entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Long && (Long) value < now - KEEP_SENT_MS) {
                editor.remove(entry.getKey());
                changed = true;
            }
        }
        if (changed) {
            editor.apply();
        }
    }

    /** Utilisé par « Vérifier maintenant » pour pouvoir retester. */
    public void clearSent() {
        sentPrefs.edit().clear().apply();
    }
}