package com.technonext.ridesharing.biddingservice.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.GlobalErrorStatusDictionary;
import com.technonext.ridesharing.biddingservice.model.common.ApiResponse;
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
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Log4j2
public class GlobalExceptionHandler {

    // Validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Object targetObject = ex.getBindingResult().getTarget();
        Class<?> targetClass = targetObject != null ? targetObject.getClass() : null;

        Map<String, String> validationErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        fieldError -> resolveJsonFieldName(targetClass, fieldError.getField()),
                        FieldError::getDefaultMessage
                ));

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                GlobalErrorStatusDictionary.VALIDATION_ERROR.getMessage(),
                GlobalErrorStatusDictionary.VALIDATION_ERROR.getStatusCode(),
                request.getRequestURI(),
                validationErrors,
                null
        );
    }

    // BadRequestAlertException
    @ExceptionHandler(BadRequestAlertException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequestAlertException(
            BadRequestAlertException ex, HttpServletRequest request) {

        log.warn("Bad request: {} | Entity: {} | Key: {}", ex.getMessage(), ex.getEntityName(), ex.getErrorKey());

        return buildErrorResponse(
                ex.getStatus(),
                ex.getMessage(),
                ex.getErrorKey(),
                request.getRequestURI(),
                null,
                ex.getEntityName()
        );
    }

    // NotFoundException
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFoundException(
            NotFoundException ex, HttpServletRequest request) {

        log.warn("Not found: {} | Entity: {} | Key: {}", ex.getMessage(), ex.getEntityName(), ex.getErrorKey());

        return buildErrorResponse(
                ex.getStatus(),
                ex.getMessage(),
                ex.getErrorKey(),
                request.getRequestURI(),
                null,
                ex.getEntityName()
        );
    }

    // RedisErrorException
    @ExceptionHandler(RedisErrorException.class)
    public ResponseEntity<ApiResponse<Object>> handleRedisErrorException(
            RedisErrorException ex, HttpServletRequest request) {

        return buildErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                GlobalErrorStatusDictionary.REDIS_ERROR.getMessage(),
                GlobalErrorStatusDictionary.REDIS_ERROR.getStatusCode(),
                request.getRequestURI(),
                null,
                null
        );
    }

    // DataAccessException
    @ExceptionHandler(org.springframework.dao.DataAccessException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataAccessException(
            org.springframework.dao.DataAccessException ex, HttpServletRequest request) {
        log.warn("Database access error: {}", ex.getMessage(), ex);
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getMessage(),
                GlobalErrorStatusDictionary.DATABASE_ACCESS_ERROR.getStatusCode(),
                request.getRequestURI(),
                null,
                null
        );
    }

    // General unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGeneralException(
            Exception ex, HttpServletRequest request) {

        log.warn("Unexpected error: {}", ex.getMessage(), ex);

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getMessage(),
                GlobalErrorStatusDictionary.INTERNAL_SERVER_ERROR.getStatusCode(),
                request.getRequestURI(),
                null,
                null
        );
    }

    // Helper to build error response
    private ResponseEntity<ApiResponse<Object>> buildErrorResponse(
            HttpStatus status,
            String message,
            String errorKey,
            String path,
            Map<String, String> errors,
            String entityName) {

        ErrorResponse errorResponse = (errors != null || entityName != null) ?
                ErrorResponse.builder()
                        .fields(errors)
                        .entityName(entityName)
                        .path(path)
                        .build()
                : null;

        return ResponseEntity.status(status)
                .body(ApiResponse.builder()
                        .status(errorKey)
                        .message(message)
                        .data(Collections.emptyList())
                        .errors(errorResponse)
                        .meta(MetaData.builder().timestamp(DateTimeUtils.getIsoTimestamp()).build())
                        .build());
    }

    // Resolve JSON property names for validation errors
    private String resolveJsonFieldName(Class<?> clazz, String fieldName) {
        if (clazz == null) return fieldName;
        try {
            Field field = clazz.getDeclaredField(fieldName);
            JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
            return (jsonProperty != null) ? jsonProperty.value() : fieldName;
        } catch (NoSuchFieldException e) {
            return fieldName;
        }
    }
}

