package com.technonext.ridesharing.biddingservice.model.dto.response;

import com.technonext.ridesharing.biddingservice.model.enums.BidCompletionStatus;
import com.technonext.ridesharing.biddingservice.model.enums.SelectionMethod;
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
public class BidCompletionResponseDTO {

    private String biddingId;
    private String tripSearchId;
    private BidCompletionStatus completionStatus;
    private String riderId;
    private SelectedDriverDTO selectedDriver;
    private FinalTripDetailsDTO finalTripDetails;
    private BidSummaryDTO bidSummary;
    private String tripHandoverToken;
    private LocalDateTime completedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectedDriverDTO {
        private String driverId;
        private String driverName;
        private String driverPhone;
        private VehicleInfoDTO vehicleInfo;
        private CurrentLocationDTO currentLocation;
        private BigDecimal rating;
        private Integer estimatedArrivalMinutes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VehicleInfoDTO {
        private String vehicleNumber;
        private String vehicleType;
        private String vehicleModel;
        private String vehicleColor;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentLocationDTO {
        private BigDecimal latitude;
        private BigDecimal longitude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FinalTripDetailsDTO {
        private BigDecimal agreedFare;
        private String currency;
        private Integer estimatedDurationMinutes;
        private BigDecimal estimatedDistanceKm;
        private Integer pickupEtaMinutes;
        private AppliedPromoDTO appliedPromo;
        private List<String> additionalServices;
        private String specialInstructions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AppliedPromoDTO {
        private String promoCode;
        private BigDecimal discountAmount;
        private BigDecimal finalFareAfterDiscount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BidSummaryDTO {
        private Integer totalDriversInvited;
        private Integer totalBidsReceived;
        private Integer counterBidsExchanged;
        private Integer bidDurationSeconds;
        private SelectionMethod selectionMethod;
    }
}