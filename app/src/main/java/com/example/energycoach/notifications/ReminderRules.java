package com.example.energycoach.notifications;

import com.example.energycoach.utils.DateHelper;

import java.util.Calendar;

public final class ReminderRules {

    private static final long MIN_MS = 60_000L;

    public static final int QUIET_START_HOUR = 22;
    public static final int QUIET_END_HOUR = 7;
    public static final int TASK_LEAD_MIN = 20;
    public static final int TASK_GRACE_MIN = 10;
    public static final int DEADLINE_LEAD_HOURS = 24;
    public static final int PLANNING_SUMMARY_MIN = 8 * 60;

    private ReminderRules() {
    }

    public static boolean isQuietTime(long now) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(now);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        return hour >= QUIET_START_HOUR || hour < QUIET_END_HOUR;
    }

    public static boolean isTaskReminderDue(long startTime, long now) {
        return startTime > now - TASK_GRACE_MIN * MIN_MS
                && startTime <= now + TASK_LEAD_MIN * MIN_MS;
    }

    public static boolean isDeadlineAlertDue(long deadline, long now) {
        return deadline > 0
                && deadline > now
                && deadline - now <= DEADLINE_LEAD_HOURS * 3_600_000L;
    }

    public static int minutesOfDay(long time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(time);
        return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
    }

    public static boolean isEnergyReminderDue(long now, int reminderMinutes, long latestLogTime) {
        return minutesOfDay(now) >= reminderMinutes
                && latestLogTime < DateHelper.startOfDay(now);
    }

    public static boolean isPlanningSummaryDue(long now) {
        return minutesOfDay(now) >= PLANNING_SUMMARY_MIN;
    }
}