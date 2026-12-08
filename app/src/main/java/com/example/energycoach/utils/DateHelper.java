package com.example.energycoach.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class DateHelper {

    private DateHelper() {
    }

    /** Retourne la date du jour, par exemple « Dimanche 6 décembre 2026 ». */
    public static String formatToday() {
        SimpleDateFormat format = new SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH);
        String text = format.format(new Date());
        if (text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase(Locale.FRENCH) + text.substring(1);
    }

    /** Formate une date en millisecondes, par exemple « 6 décembre 2026 ». */
    public static String formatDate(long millis) {
        SimpleDateFormat format = new SimpleDateFormat("d MMMM yyyy", Locale.FRENCH);
        return format.format(new Date(millis));
    }

    /** Durée en minutes : « 45 min », « 2 h », « 1 h 30 ». */
    public static String formatDuration(int minutes) {
        if (minutes < 60) {
            return minutes + " min";
        }
        int hours = minutes / 60;
        int rest = minutes % 60;
        if (rest == 0) {
            return hours + " h";
        }
        return hours + " h " + String.format(Locale.FRENCH, "%02d", rest);
    }

    /** Minutes depuis minuit en heure lisible : 540 devient « 09h00 ». */
    public static String formatMinutes(int minutesSinceMidnight) {
        return String.format(Locale.FRENCH, "%02dh%02d",
                minutesSinceMidnight / 60, minutesSinceMidnight % 60);
    }

    /** Minuit (heure locale) du jour contenant la date donnée. */
    public static long startOfDay(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    /** Minuit du lendemain (heure locale). */
    public static long startOfNextDay(long millis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(startOfDay(millis));
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTimeInMillis();
    }

    /**
     * Le sélecteur de date Material renvoie minuit UTC.
     * On le convertit en 23h59 du même jour, en heure locale.
     */
    public static long endOfDayFromPicker(long pickerUtcMillis) {
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setTimeInMillis(pickerUtcMillis);
        Calendar local = Calendar.getInstance();
        local.clear();
        local.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH),
                utc.get(Calendar.DAY_OF_MONTH), 23, 59, 0);
        return local.getTimeInMillis();
    }

    /** Opération inverse : date locale vers minuit UTC, pour présélectionner le sélecteur. */
    public static long toPickerUtc(long localMillis) {
        Calendar local = Calendar.getInstance();
        local.setTimeInMillis(localMillis);
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        return utc.getTimeInMillis();
    }
}