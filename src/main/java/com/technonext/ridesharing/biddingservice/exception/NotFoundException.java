package com.technonext.ridesharing.biddingservice.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

@EqualsAndHashCode(callSuper = true)
@Data
public class NotFoundException extends RuntimeException {
    private final String entityName;
    private final String errorKey;
    private final HttpStatus status;

    public NotFoundException(String message, String entityName, String errorKey) {
        this(message, entityName, errorKey, HttpStatus.NOT_FOUND);
    }

    public NotFoundException(String message, String entityName, String errorKey, HttpStatus status) {
        super(message);
        this.entityName = entityName;
        this.errorKey = errorKey;
        this.status = status;
    }
}