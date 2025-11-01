package com.technonext.ridesharing.biddingservice.constant.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Bidding session lifecycle status codes and messages.
 * Handles: Session creation, fetching, cancellation, extension, driver management
 */
@Getter
@RequiredArgsConstructor
public enum BiddingSessionStatusDictionary {

    // =============================
    // Success Codes (108-001-000x-0)
    // =============================

    SESSION_CREATED_SUCCESS("108-001-0001-0", "Bidding session created successfully"),
    SESSION_FETCHED_SUCCESS("108-001-0002-0", "Bidding session fetched successfully"),
    SESSION_CANCELLED_SUCCESS("108-001-0003-0", "Bidding session cancelled successfully"),
    SESSION_EXTENDED_SUCCESS("108-001-0004-0", "Bidding session timeout extended successfully"),
    DRIVERS_ADDED_SUCCESS("108-001-0005-0", "Drivers added successfully to bidding session"),
    SESSION_ENDED_SUCCESS("108-001-0006-0", "Bidding session ended successfully"),

    // =============================
    // Error Codes (108-001-100x-1)
    // =============================

    SESSION_CREATION_FAILED("108-001-1001-1", "Failed to create bidding session"),
    SESSION_NOT_FOUND("108-001-1002-1", "Bidding session not found"),
    SESSION_ALREADY_ENDED("108-001-1003-1", "Bidding session already ended"),
    SESSION_EXPIRED("108-001-1004-1", "Bidding session expired due to timeout"),
    SESSION_JOIN_FAILED("108-001-1005-1", "Failed to join bidding session"),
    SESSION_CANCELLATION_FAILED("108-001-1006-1", "Failed to cancel bidding session"),
    SESSION_EXTENSION_FAILED("108-001-1007-1", "Failed to extend bidding session"),
    USER_HAS_ACTIVE_SESSION("108-001-1008-1", "User already has an active bidding session"),
    DRIVERS_ADD_FAILED("108-001-1009-1", "Failed to add drivers to session");

    private final String statusCode;
    private final String message;
}