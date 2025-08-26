package com.technonext.ridesharing.biddingservice.constant.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Bidding session related status codes and messages.
 */
@Getter
@RequiredArgsConstructor
public enum BiddingSessionStatusDictionary {

    // =============================
    // Success Codes (200-001-000x)
    // =============================

    SESSION_CREATED_SUCCESS("200-001-0001-0", "Bidding session created successfully"),        // POST /bidding/sessions
    SESSION_FETCHED_SUCCESS("200-001-0002-0", "Bidding session fetched successfully"),        // GET /bidding/sessions/{id}
    SESSION_CANCELLED_SUCCESS("200-001-0003-0", "Bidding session cancelled successfully"),    // PUT /bidding/sessions/{id}/cancel
    SESSION_EXTENDED_SUCCESS("200-001-0004-0", "Bidding session timeout extended successfully"), // PUT /bidding/sessions/{id}/extend

    // Optional existing codes for other operations
    SESSION_LIST_SUCCESS("200-001-0005-0", "Bidding sessions listed successfully"),
    SESSION_JOIN_SUCCESS("200-001-0006-0", "Joined bidding session successfully"),
    SESSION_END_SUCCESS("200-001-0007-0", "Bidding session ended successfully"),
    BID_PLACED_SUCCESS("200-001-0008-0", "Bid placed successfully"),
    BID_ACCEPTED_SUCCESS("200-001-0009-0", "Bid accepted successfully"),
    BID_REJECTED_SUCCESS("200-001-0010-0", "Bid rejected successfully"),

    // =============================
    // Error Codes (200-001-100x, 200-001-200x, …)
    // =============================

    SESSION_CREATION_FAILED("200-001-1001-1", "Failed to create bidding session"),
    SESSION_NOT_FOUND("200-001-1002-1", "Bidding session not found"),
    SESSION_ALREADY_ENDED("200-001-1003-1", "Bidding session already ended"),
    SESSION_EXPIRED("200-001-1004-1", "Bidding session expired"),
    SESSION_JOIN_FAILED("200-001-1005-1", "Failed to join bidding session"),
    BID_PLACEMENT_FAILED("200-001-2001-1", "Failed to place bid"),
    BID_NOT_FOUND("200-001-2002-1", "Bid not found"),
    BID_ACCEPT_FAILED("200-001-2003-1", "Failed to accept bid"),
    BID_REJECT_FAILED("200-001-2004-1", "Failed to reject bid"),
    SESSION_CANCELLATION_FAILED("200-001-1006-1", "Failed to cancel bidding session"),
    SESSION_EXTENSION_FAILED("200-001-1007-1", "Failed to extend bidding session");

    private final String statusCode;
    private final String message;
}
