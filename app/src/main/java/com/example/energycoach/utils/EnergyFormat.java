package com.example.energycoach.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class EnergyFormat {

    private EnergyFormat() {
    }
    public static String formatDateTime(long millis) {
        SimpleDateFormat format = new SimpleDateFormat("d MMMM yyyy 'à' HH'h'mm", Locale.FRENCH);
        return format.format(new Date(millis));
    }

    public static String timeRange(long start, long end) {
        SimpleDateFormat endFormat = new SimpleDateFormat("HH'h'mm", Locale.FRENCH);
        return formatDateTime(start) + " – " + endFormat.format(new Date(end));
    }

    public static String sleep(double hours) {
        return DateHelper.formatDuration((int) Math.round(hours * 60));
    }
}