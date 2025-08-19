// File: BidInitiationRequestDTO.java
package com.technonext.ridesharing.biddingservice.model.dto.request;

import com.technonext.ridesharing.biddingservice.model.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidInitiationRequestDTO {

    @NotNull
    private String bidInitiationId;

    @NotNull
    private String tripSearchId;

    @NotNull
    private String riderId;

    @NotNull
    private SelectedServiceDTO selectedService;

    @NotNull
    private TripDetailsDTO tripDetails;

    @NotNull
    private FareEstimateDTO fareEstimate;

    @NotEmpty
    private List<AvailableDriverDTO> availableDrivers;

    private PromoDetailsDTO promoDetails;

    @NotNull
    private AutoAcceptanceConfigDTO autoAcceptanceConfig;

    @NotNull
    private BidConfigurationDTO bidConfiguration;

    private RiderPreferencesDTO riderPreferences;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectedServiceDTO {
        @NotNull
        private ServiceType serviceType;

        @NotNull
        private ServiceOption serviceOption;

        @NotNull
        private BookingType bookingType;

        @NotNull
        private ServiceCategory serviceCategory;

        @NotNull
        private ScheduleType scheduleType;

        @NotNull
        private TripType tripType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TripDetailsDTO {
        @NotNull
        private LocationDTO pickup;

        @NotNull
        private LocationDTO dropOff;

        private List<LocationDTO> stoppages;

        @Positive
        private BigDecimal estimatedDistanceKm;

        @Positive
        private Integer estimatedDurationMinutes;

        @Positive
        private Integer pickupEtaMinutes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationDTO {
        @NotNull
        private BigDecimal latitude;

        @NotNull
        private BigDecimal longitude;

        private String address;

        private ZoneInfoDTO zoneInfo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ZoneInfoDTO {
        private Integer zoneId;
        private String zoneName;
        private String zoneCode;
        private ZoneCategory zoneCategory;
        private List<ZoneTag> zoneTags;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareEstimateDTO {
        @Positive
        private BigDecimal suggestedFare;

        @Positive
        private BigDecimal minFare;

        @Positive
        private BigDecimal maxFare;

        @NotNull
        private String currency;

        @Positive
        private BigDecimal surgeMultiplier;

        private FareDetailsDTO fareDetails;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareDetailsDTO {
        private BigDecimal baseFare;
        private BigDecimal distanceFare;
        private BigDecimal timeFare;
        private BigDecimal safetyCoverageFee;
        private String fareCalculationType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailableDriverDTO {
        @NotNull
        private String driverId;

        private String driverName;
        private String driverPhone;
        private VehicleInfoDTO vehicleInfo;
        private LocationDTO currentLocation;
        private BigDecimal rating;
        private Integer totalTrips;
        private Integer priorityScore;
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
    public static class PromoDetailsDTO {
        private boolean hasPromo;
        private String promoCode;
        private DiscountType discountType;
        private BigDecimal discountValue;
        private BigDecimal maxDiscountCap;
        private BigDecimal finalFareAfterPromo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AutoAcceptanceConfigDTO {
        private boolean autoAcceptEnabled;

        @Positive
        private BigDecimal autoAcceptMaxFare;

        @Positive
        private BigDecimal riderSelectedMaxFare;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BidConfigurationDTO {
        @Min(15)
        private Integer bidTimeoutSeconds = 45;

        @Min(1)
        private Integer maxCounterBids = 3;

        private boolean allowDriverNegotiation = true;

        @Positive
        private BigDecimal minBidAmount;

        @Positive
        private BigDecimal maxBidAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RiderPreferencesDTO {
        private ServiceType preferredVehicleType;
        private boolean acRequired;
        private boolean femaleDriverPreferred;
        private String paymentMethod;
    }
}
