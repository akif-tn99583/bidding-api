package com.technonext.ridesharing.biddingservice.constant.status_dictionary;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Global error related status codes & messages.
 */
@Getter
@RequiredArgsConstructor
public enum GlobalErrorStatusDictionary {

    //Success code & messages


    // Error code & messages
    VALIDATION_ERROR("999-000-0000-1", "Validation error"),
    INTERNAL_SERVER_ERROR("999-000-0001-1", "Unexpected error for data processing.");

    private final String statusCode;
    private final String message;

}

