package com.technonext.ridesharing.biddingservice.exception;

import lombok.Getter;

@Getter
public class RedisErrorException extends CommonException {

    public RedisErrorException(String message, String errorCode) {
        super(message, errorCode);
    }
}
