package com.technonext.ridesharing.biddingservice.constant.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Bidding related status codes.
 */
@Getter
@RequiredArgsConstructor
public enum BiddingSessionStatusDictionary {

    // =============================
    // Success Codes (200-001-000x)
    // =============================

    SESSION_CREATED_SUCCESS("200-001-0001-0", "Bidding session created successfully"),        // /bidding/sessions
    SESSION_FETCH_SUCCESS("200-001-0002-0", "Bidding session retrieved successfully"),        // /bidding/sessions/{id}
    SESSION_LIST_SUCCESS("200-001-0003-0", "Bidding sessions listed successfully"),           // /bidding/sessions
    SESSION_JOIN_SUCCESS("200-001-0004-0", "Joined bidding session successfully"),            // /bidding/sessions/{id}/join
    SESSION_END_SUCCESS("200-001-0005-0", "Bidding session ended successfully"),              // /bidding/sessions/{id}/end
    BID_PLACED_SUCCESS("200-001-0006-0", "Bid placed successfully"),                          // /bidding/sessions/{id}/bids
    BID_ACCEPTED_SUCCESS("200-001-0007-0", "Bid accepted successfully"),                      // /bidding/sessions/{id}/bids/{bidId}/accept
    BID_REJECTED_SUCCESS("200-001-0008-0", "Bid rejected successfully"),                      // /bidding/sessions/{id}/bids/{bidId}/reject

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
    BID_REJECT_FAILED("200-001-2004-1", "Failed to reject bid");

    private final String statusCode;
    private final String message;
}
