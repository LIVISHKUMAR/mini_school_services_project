package com.school.common.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Format LocalDate to string
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : null;
    }

    // Format LocalDateTime to string
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATE_TIME_FORMATTER) : null;
    }

    // Parse string to LocalDate
    public static LocalDate parseDate(String dateStr) {
        return dateStr != null ? LocalDate.parse(dateStr, DATE_FORMATTER) : null;
    }

    // Check if date is today
    public static boolean isToday(LocalDate date) {
        return date.equals(LocalDate.now());
    }

    // Check if date is in the past
    public static boolean isPast(LocalDate date) {
        return date.isBefore(LocalDate.now());
    }

    // Check if date is in the future
    public static boolean isFuture(LocalDate date) {
        return date.isAfter(LocalDate.now());
    }

    // Calculate age from date of birth
    public static int calculateAge(LocalDate birthDate) {
        return (int) ChronoUnit.YEARS.between(birthDate, LocalDate.now());
    }

    // Get start of day
    public static LocalDateTime startOfDay(LocalDate date) {
        return date.atStartOfDay();
    }

    // Get end of day
    public static LocalDateTime endOfDay(LocalDate date) {
        return date.atTime(23, 59, 59);
    }
}