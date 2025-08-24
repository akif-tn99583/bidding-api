package com.technonext.ridesharing.biddingservice.util;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class DateTimeUtils {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneOffset.UTC);

    public static String getIsoTimestamp() {
        return ISO_FORMATTER.format(Instant.now());
    }
}