package com.technonext.ridesharing.biddingservice.service.util;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class DateTimeService {

    private final ZoneId systemZone = ZoneId.systemDefault();

    /**
     * Get current LocalDateTime
     */
    public LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now();
    }

    /**
     * Calculate session timeout based on current time and timeout minutes
     */
    public LocalDateTime calculateSessionTimeout(int timeoutMinutes) {
        return getCurrentDateTime().plusMinutes(timeoutMinutes);
    }

    /**
     * Extend existing timeout by additional minutes
     */
    public LocalDateTime extendTimeout(LocalDateTime currentTimeout, int additionalMinutes) {
        return currentTimeout.plusMinutes(additionalMinutes);
    }

    /**
     * Convert LocalDateTime to Instant using system default timezone
     */
    public Instant convertToInstant(LocalDateTime localDateTime) {
        return localDateTime != null ?
                localDateTime.atZone(systemZone).toInstant() : null;
    }

    /**
     * Convert Instant to LocalDateTime using system default timezone
     */
    public LocalDateTime convertToLocalDateTime(Instant instant) {
        return instant != null ?
                LocalDateTime.ofInstant(instant, systemZone) : null;
    }

    /**
     * Check if a datetime is in the past
     */
    public boolean isInPast(LocalDateTime dateTime) {
        return dateTime.isBefore(getCurrentDateTime());
    }

    /**
     * Check if a session has timed out
     */
    public boolean hasSessionTimedOut(LocalDateTime sessionTimeoutAt) {
        return isInPast(sessionTimeoutAt);
    }

    /**
     * Get the system timezone ID
     */
    public ZoneId getSystemZoneId() {
        return systemZone;
    }
}