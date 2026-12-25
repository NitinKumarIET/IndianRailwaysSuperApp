package com.railways.superapp.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility functions for railway time calculation, duration formatting, and timetable differences.
 */
public class TimeUtils {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public static String calculateDuration(String depTime, String arrTime, int dayDiff) {
        try {
            if (depTime == null || arrTime == null || depTime.equals("--") || arrTime.equals("--")) {
                return "--";
            }
            LocalTime dep = LocalTime.parse(depTime.trim(), TIME_FORMATTER);
            LocalTime arr = LocalTime.parse(arrTime.trim(), TIME_FORMATTER);

            int depMins = dep.getHour() * 60 + dep.getMinute();
            int arrMins = arr.getHour() * 60 + arr.getMinute() + (dayDiff * 24 * 60);

            int diffMins = arrMins - depMins;
            if (diffMins < 0) {
                diffMins += 24 * 60; // Crosses midnight on same nominal day
            }

            int hours = diffMins / 60;
            int minutes = diffMins % 60;

            if (hours > 0 && minutes > 0) {
                return hours + "h " + minutes + "m";
            } else if (hours > 0) {
                return hours + "h";
            } else {
                return minutes + "m";
            }
        } catch (Exception e) {
            return "--";
        }
    }

    public static int parseTimeToMinutes(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty() || timeStr.equals("--")) return 0;
        try {
            String[] parts = timeStr.trim().split(":");
            return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    public static String formatMinutesToTime(int totalMinutes) {
        int normalized = ((totalMinutes % 1440) + 1440) % 1440;
        int hours = normalized / 60;
        int mins = normalized % 60;
        return String.format("%02d:%02d", hours, mins);
    }
}
