package com.technonext.ridesharing.biddingservice.model.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionCompletedEvent {
    private String sessionId;
    private String selectedDriverId;
    private BigDecimal finalAgreedFare;
    private String selectionMethod;
    private LocalDateTime completedAt;
}