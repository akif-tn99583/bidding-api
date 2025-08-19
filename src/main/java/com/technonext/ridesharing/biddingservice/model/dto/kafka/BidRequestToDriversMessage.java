package com.technonext.ridesharing.biddingservice.model.dto.kafka;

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
public class BidRequestToDriversMessage {

    private String biddingId;
    private List<String> driverIds;
    private TripDetailsMessage tripDetails;
    private FareInfoMessage fareInfo;
    private BidConfigMessage bidConfig;
    private RiderInfoMessage riderInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TripDetailsMessage {
        private String pickupAddress;
        private String dropoffAddress;
        private BigDecimal estimatedDistanceKm;
        private Integer estimatedDurationMinutes;
        private CoordinatesMessage pickupCoordinates;
        private CoordinatesMessage dropoffCoordinates;
        private List<StoppageMessage> stoppages;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CoordinatesMessage {
        private BigDecimal latitude;
        private BigDecimal longitude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StoppageMessage {
        private String address;
        private BigDecimal latitude;
        private BigDecimal longitude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareInfoMessage {
        private BigDecimal suggestedFare;
        private BigDecimal minFare;
        private BigDecimal maxFare;
        private String currency;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BidConfigMessage {
        private Integer timeoutSeconds;
        private LocalDateTime expiresAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RiderInfoMessage {
        private BigDecimal riderRating;
        private Integer totalTrips;
        private String paymentMethod;
    }
}