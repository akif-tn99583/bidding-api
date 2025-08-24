package com.technonext.ridesharing.biddingservice.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

@EqualsAndHashCode(callSuper = true)
@Data
public class BadRequestAlertException extends RuntimeException {
    private final String entityName;
    private final String errorKey;
    private final HttpStatus status;

    public BadRequestAlertException(String message, String entityName, String errorKey) {
        this(message, entityName, errorKey, HttpStatus.BAD_REQUEST);
    }

    public BadRequestAlertException(String message, String entityName, String errorKey, HttpStatus status) {
        super(message);
        this.entityName = entityName;
        this.errorKey = errorKey;
        this.status = status;
    }
}
