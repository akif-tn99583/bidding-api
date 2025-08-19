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
public class NewBidReceivedForRiderMessage {

    private String biddingId;
    private String riderId;
    private NewBidMessage newBid;
    private Integer bidRank;
    private Integer totalBids;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NewBidMessage {
        private String driverId;
        private String driverName;
        private BigDecimal driverRating;
        private String driverPhoto;
        private Integer totalTrips;
        private BigDecimal proposedFare;
        private Integer estimatedArrivalMinutes;
        private VehicleInfoMessage vehicleInfo;
        private String driverMessage;
        private List<String> additionalServices;
        private CurrentLocationMessage currentLocation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VehicleInfoMessage {
        private String vehicleNumber;
        private String vehicleModel;
        private String vehicleColor;
        private String vehiclePhoto;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentLocationMessage {
        private BigDecimal latitude;
        private BigDecimal longitude;
    }
}