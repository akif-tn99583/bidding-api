package com.technonext.ridesharing.biddingservice.model.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverBidSubmissionDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String driverId;

    @NotNull
    private DriverBidDTO driverBid;

    private DriverLocationDTO driverLocation;

    private LocalDateTime bidSubmissionTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DriverBidDTO {
        @Positive
        private BigDecimal proposedFare;

        @Positive
        private Integer estimatedArrivalMinutes;

        private List<String> additionalServices;
        private String driverMessage;
        private List<String> vehicleAmenities;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DriverLocationDTO {
        @NotNull
        private BigDecimal latitude;

        @NotNull
        private BigDecimal longitude;

        private LocalDateTime updatedAt;
    }
}