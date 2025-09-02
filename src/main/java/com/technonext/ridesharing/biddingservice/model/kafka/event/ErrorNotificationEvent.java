package com.technonext.ridesharing.biddingservice.model.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorNotificationEvent {
    private String sessionId;
    private String recipient; // userId or driverId to notify about error
    private String errorType; // BID_ACTION_FAILED, SESSION_ERROR, etc.
    private String errorMessage;
    private String userFriendlyMessage; // Message to show to the client
}