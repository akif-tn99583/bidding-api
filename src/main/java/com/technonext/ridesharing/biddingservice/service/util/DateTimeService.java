package com.technonext.ridesharing.biddingservice.service.util;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

//@Service
public class DateTimeService {

    private static final ZoneId systemZone = ZoneId.systemDefault();

    /**
     * Get current LocalDateTime
     */
    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now();
    }

    /**
     * Calculate session timeout based on current time and timeout minutes
     */
    public static LocalDateTime calculateSessionTimeout(int timeoutMinutes) {
        return getCurrentDateTime().plusMinutes(timeoutMinutes);
    }

    /**
     * Extend existing timeout by additional minutes
     */
    public static LocalDateTime extendTimeout(LocalDateTime currentTimeout, int additionalMinutes) {
        return currentTimeout.plusMinutes(additionalMinutes);
    }

    /**
     * Convert LocalDateTime to Instant using system default timezone
     */
    public static Instant convertToInstant(LocalDateTime localDateTime) {
        return localDateTime != null ?
                localDateTime.atZone(systemZone).toInstant() : null;
    }

    /**
     * Convert Instant to LocalDateTime using system default timezone
     */
    public static LocalDateTime convertToLocalDateTime(Instant instant) {
        return instant != null ?
                LocalDateTime.ofInstant(instant, systemZone) : null;
    }

    /**
     * Check if a datetime is in the past
     */
    public static boolean isInPast(LocalDateTime dateTime) {
        return dateTime.isBefore(getCurrentDateTime());
    }

    /**
     * Check if a session has timed out
     */
    public static boolean hasSessionTimedOut(LocalDateTime sessionTimeoutAt) {
        return isInPast(sessionTimeoutAt);
    }

    /**
     * Get the system timezone ID
     */
    public static ZoneId getSystemZoneId() {
        return systemZone;
    }
}