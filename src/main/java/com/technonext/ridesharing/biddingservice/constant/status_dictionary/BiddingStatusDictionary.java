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
    // Success Codes (200-002-000x)
    // =============================

    ACTIVE_BIDS_FETCHED("102-002-0001-0", "Active bids retrieved successfully"),      // GET /bidding/active-bids
    BID_CREATED_SUCCESS("102-002-0002-0", "Bid created successfully"),                // POST /bidding/bids
    PERFORM_BID_ACTION_SUCCESS("102-002-0003-0", "Bid action is performed successfully"),                // PUT /bidding/{bidId}

    // =============================
    // Error Codes (200-002-100x, 200-002-200x, …)
    // =============================

    ACTIVE_BIDS_FETCH_FAILED("102-002-1001-1", "Failed to fetch active bids"),
    BID_CREATION_FAILED("102-002-1002-1", "Failed to create bid"),
    BID_UPDATE_FAILED("102-002-1003-1", "Failed to update bid"),
    BID_NOT_FOUND("102-002-2001-1", "Bid not found"),
    BID_ACTION_NOT_ALLOWED("102-002-2002-1", "Action not allowed on this bid");

    private final String statusCode;
    private final String message;
}
