package com.technonext.ridesharing.biddingservice.exception;

import lombok.Getter;

@Getter
public class BiddingException extends CommonException {

    public BiddingException(String message, String errorCode) {
        super(message, errorCode);
    }
}
