package com.example.energycoach.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Formatage des données du journal énergétique et du planning. */
public final class EnergyFormat {

    private EnergyFormat() {
    }

    /** Par exemple « 6 décembre 2026 à 09h30 ». */
    public static String formatDateTime(long millis) {
        SimpleDateFormat format = new SimpleDateFormat("d MMMM yyyy 'à' HH'h'mm", Locale.FRENCH);
        return format.format(new Date(millis));
    }

    /** Par exemple « 6 décembre 2026 à 09h00 – 10h00 ». */
    public static String timeRange(long start, long end) {
        SimpleDateFormat endFormat = new SimpleDateFormat("HH'h'mm", Locale.FRENCH);
        return formatDateTime(start) + " – " + endFormat.format(new Date(end));
    }

    /** Durée de sommeil en heures décimales : 7.5 devient « 7 h 30 ». */
    public static String sleep(double hours) {
        return DateHelper.formatDuration((int) Math.round(hours * 60));
    }
}