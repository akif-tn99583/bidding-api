package com.technonext.ridesharing.biddingservice.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.GlobalErrorStatusDictionary;
import com.technonext.ridesharing.biddingservice.model.common.ErrorResponse;
import com.technonext.ridesharing.biddingservice.model.common.MetaData;
import com.technonext.ridesharing.biddingservice.util.DateTimeUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Log4j2
public class GlobalExceptionHandler {

    // Handles validation errors (Bad Request)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {

        Object targetObject = ex.getBindingResult().getTarget();
        Class<?> targetClass = targetObject != null ? targetObject.getClass() : null;

        Map<String, String> validationErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        fieldError -> resolveJsonFieldName(targetClass, fieldError.getField()),
                        FieldError::getDefaultMessage
                ));

        return buildErrorResponse(HttpStatus.BAD_REQUEST, GlobalErrorStatusDictionary.VALIDATION_ERROR.getMessage(),
                GlobalErrorStatusDictionary.VALIDATION_ERROR.getStatusCode(), request.getRequestURI(), validationErrors);
    }

    // Handles BadRequestAlertException
    @ExceptionHandler(BadRequestAlertException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestAlertException(BadRequestAlertException ex, HttpServletRequest request) {
        log.warn("Bad request: {} | Entity: {} | Key: {}", ex.getMessage(), ex.getEntityName(), ex.getErrorKey());
        return buildErrorResponse(ex.getStatus(), ex.getMessage(), ex.getErrorKey(), request.getRequestURI(), null, ex.getEntityName());
    }

    // Handles all unexpected errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex, HttpServletRequest request) {
        log.warn("Unexpected error: {}", ex.getMessage(), ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode(), request.getRequestURI(), null);
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message, String errorKey, String path, Map<String, String> errors) {
        return buildErrorResponse(status, message, errorKey, path, errors, null);
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message, String errorKey, String path, Map<String, String> errors, String entityName) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.builder()
                        .status(errorKey)
                        .message(message)
                        .path(path)
                        .entityName(entityName)
                        .errors(errors)
                        .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                        .build());
    }

    private String resolveJsonFieldName(Class<?> clazz, String fieldName) {
        if (clazz == null) return fieldName;

        try {
            Field field = clazz.getDeclaredField(fieldName);
            JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
            return (jsonProperty != null) ? jsonProperty.value() : fieldName;
        } catch (NoSuchFieldException e) {
            // Could be a nested or renamed field, fallback to original name
            return fieldName;
        }
    }

}
