package com.technonext.ridesharing.biddingservice.constant.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Bid related status codes.
 */
@Getter
@RequiredArgsConstructor
public enum BiddingStatusDictionary {

    // =============================
    // Success Codes
    // =============================

    ACTIVE_BIDS_FETCHED("108-002-0001-0", "Active bids retrieved successfully"),
    BID_CREATED_SUCCESS("108-002-0002-0", "Bid created successfully"),
    PERFORM_BID_ACTION_SUCCESS("108-002-0003-0", "Bid action is performed successfully"),

    // =============================
    // Error Codes
    // =============================

    ACTIVE_BIDS_FETCH_FAILED("108-002-1001-1", "Failed to fetch active bids"),
    BID_CREATION_FAILED("108-002-1002-1", "Failed to create bid"),
    BID_UPDATE_FAILED("108-002-1003-1", "Failed to update bid"),
    BID_NOT_FOUND("108-002-2001-1", "Bid not found"),
    BID_ACTION_NOT_ALLOWED("108-002-2002-1", "Action not allowed on this bid"),
    BID_NOT_AVAILABLE("108-002-2003-1", "Bid is no longer available");

    private final String statusCode;
    private final String message;
}