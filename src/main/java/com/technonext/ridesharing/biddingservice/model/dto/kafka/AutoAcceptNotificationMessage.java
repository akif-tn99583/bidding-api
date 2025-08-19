package com.technonext.ridesharing.biddingservice.model.dto.kafka;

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
public class AutoAcceptNotificationMessage {

    private String biddingId;
    private String riderId;
    private boolean autoAccepted;
    private SelectedDriverMessage selectedDriver;
    private String tripId;
    private LocalDateTime autoAcceptedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectedDriverMessage {
        private String driverId;
        private String driverName;
        private BigDecimal proposedFare;
        private Integer estimatedArrivalMinutes;
        private String reason;
    }
}