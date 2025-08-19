package com.technonext.ridesharing.biddingservice.model.dto.kafka;

import com.technonext.ridesharing.biddingservice.model.enums.BidCompletionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidCompletedNotificationMessage {

    private String biddingId;
    private String riderId;
    private List<String> notifiedDriverIds;
    private BidCompletionStatus completionReason;
    private String tripId;
    private SelectedDriverMessage selectedDriver;
    private LocalDateTime completedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectedDriverMessage {
        private String driverId;
        private String driverName;
        private String driverPhone;
        private BigDecimal finalFare;
        private Integer estimatedArrivalMinutes;
        private VehicleInfoMessage vehicleInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VehicleInfoMessage {
        private String vehicleNumber;
        private String vehicleModel;
        private String vehicleColor;
    }
}