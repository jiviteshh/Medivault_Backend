package com.medivault.util;

import java.time.*;
import java.util.Objects;

/**
 * Centralized time utility.
 * Uses UTC to avoid timezone inconsistencies.
 */
public final class DateUtil {

    private static final ZoneId UTC = ZoneOffset.UTC;
    private static final Clock CLOCK = Clock.systemUTC();

    private DateUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    /* ============================================================
       Current Time (UTC)
       ============================================================ */

    public static LocalDateTime now() {
        return LocalDateTime.now(CLOCK);
    }

    public static Instant nowInstant() {
        return Instant.now(CLOCK);
    }

    /* ============================================================
       Expiry Calculations
       ============================================================ */

    public static LocalDateTime minutesFromNow(long minutes) {
        if (minutes < 0) {
            throw new IllegalArgumentException("Minutes cannot be negative");
        }
        return now().plusMinutes(minutes);
    }

    public static LocalDateTime secondsFromNow(long seconds) {
        if (seconds < 0) {
            throw new IllegalArgumentException("Seconds cannot be negative");
        }
        return now().plusSeconds(seconds);
    }

    /* ============================================================
       Expiry Validation
       ============================================================ */

    public static boolean isExpired(LocalDateTime expiryTime) {
        requireNonNull(expiryTime);
        return expiryTime.isBefore(now());
    }

    public static boolean isActive(LocalDateTime expiryTime) {
        requireNonNull(expiryTime);
        return expiryTime.isAfter(now());
    }

    /* ============================================================
       Duration Helpers
       ============================================================ */

    public static long secondsBetween(LocalDateTime start, LocalDateTime end) {
        requireNonNull(start);
        requireNonNull(end);
        return Duration.between(start, end).getSeconds();
    }

    public static long minutesBetween(LocalDateTime start, LocalDateTime end) {
        requireNonNull(start);
        requireNonNull(end);
        return Duration.between(start, end).toMinutes();
    }

    public static long hoursBetween(LocalDateTime start, LocalDateTime end) {
        requireNonNull(start);
        requireNonNull(end);
        return Duration.between(start, end).toHours();
    }

    /* ============================================================
       Helpers
       ============================================================ */

    private static void requireNonNull(LocalDateTime time) {
        Objects.requireNonNull(time, "DateTime cannot be null");
    }
}
