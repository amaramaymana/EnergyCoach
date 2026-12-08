package com.example.energycoach.notifications;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.annotation.StringRes;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.energycoach.R;
import com.example.energycoach.activities.MainActivity;

public final class NotificationHelper {

    public static final String CHANNEL_TASKS = "energycoach_tasks";
    public static final String CHANNEL_DEADLINES = "energycoach_deadlines";
    public static final String CHANNEL_ENERGY = "energycoach_energy";
    public static final String CHANNEL_PLANNING = "energycoach_planning";

    private NotificationHelper() {
    }

    /** Crée les canaux (sans effet s'ils existent déjà). Android 8.0+ seulement. */
    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }
        manager.createNotificationChannel(channel(context, CHANNEL_TASKS,
                R.string.notif_channel_tasks, R.string.notif_channel_tasks_desc,
                NotificationManager.IMPORTANCE_HIGH));
        manager.createNotificationChannel(channel(context, CHANNEL_DEADLINES,
                R.string.notif_channel_deadlines, R.string.notif_channel_deadlines_desc,
                NotificationManager.IMPORTANCE_HIGH));
        manager.createNotificationChannel(channel(context, CHANNEL_ENERGY,
                R.string.notif_channel_energy, R.string.notif_channel_energy_desc,
                NotificationManager.IMPORTANCE_DEFAULT));
        manager.createNotificationChannel(channel(context, CHANNEL_PLANNING,
                R.string.notif_channel_planning, R.string.notif_channel_planning_desc,
                NotificationManager.IMPORTANCE_DEFAULT));
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private static NotificationChannel channel(Context context, String id,
                                               @StringRes int name, @StringRes int description,
                                               int importance) {
        NotificationChannel channel =
                new NotificationChannel(id, context.getString(name), importance);
        channel.setDescription(context.getString(description));
        return channel;
    }

    /** Vrai si l'application a le droit d'afficher des notifications. */
    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /**
     * Affiche une notification.
     *
     * @param navDestination identifiant (R.id.…) de l'écran à ouvrir au toucher, 0 = accueil
     * @return false si les notifications ne sont pas autorisées (rien n'est envoyé)
     */
    @SuppressLint("MissingPermission") // la permission est vérifiée par canNotify
    public static boolean show(Context context, String channelId, int notificationId,
                               String title, String text, int navDestination) {
        if (!canNotify(context)) {
            return false;
        }
        createChannels(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (navDestination != 0) {
            intent.putExtra(MainActivity.EXTRA_DESTINATION, navDestination);
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(context, notificationId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_logo)
                .setColor(ContextCompat.getColor(context, R.color.night_blue))
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build();

        NotificationManagerCompat.from(context).notify(notificationId, notification);
        return true;
    }
}