package com.technonext.ridesharing.biddingservice.model.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorEvent {
    private String sessionId;
    private String errorType; // SESSION_CREATION_FAILED, COMMAND_PROCESSING_FAILED, etc.
    private String errorMessage;
    private String originalCommand;
    private String stackTrace;
}