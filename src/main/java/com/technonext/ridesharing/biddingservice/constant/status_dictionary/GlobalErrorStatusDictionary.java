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
    INTERNAL_SERVER_ERROR("999-000-0001-1", "Something went wrong. Please try again"),
    RATE_LIMIT_EXCEEDED("999-000-0002-1", "Too many requests. Try again later"),
    RESEND_TOO_SOON("999-000-0003-1", "Please wait before requesting a new OTP"),
    REDIS_ERROR("999-000-0004-1", "Something went wrong. Please try again"),
    DATABASE_ACCESS_ERROR("999-000-0005-1", "Something went wrong. Please try again");

    private final String statusCode;
    private final String message;

}

