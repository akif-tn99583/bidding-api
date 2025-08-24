package com.technonext.ridesharing.biddingservice.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBiddingSessionRequest {

    @NotBlank(message = "Trip batch number must not be blank")
    private String tripBatchNumber;

    @NotBlank(message = "Trip search ID must not be blank")
    private String tripSearchId;

    @NotBlank(message = "Trip request ID must not be blank")
    private String tripRequestId;

    @NotBlank(message = "Driver ID must not be blank")
    private String driverId;

    @NotNull(message = "Selected service must not be null")
    private SelectedServiceDTO selectedService;

    @NotNull(message = "Trip details must not be null")
    private TripDetailsDTO tripDetails;

    @NotNull(message = "Fare estimate must not be null")
    private FareEstimateDTO fareEstimate;

    @NotEmpty(message = "Available drivers list must not be empty")
    private List<AvailableDriverDTO> availableDrivers;

    private PromoDetailsDTO promoDetails;

    @NotNull(message = "Auto acceptance config must not be null")
    private AutoAcceptanceConfigDTO autoAcceptanceConfig;

    @NotNull(message = "Bid configuration must not be null")
    private BidConfigurationDTO bidConfiguration;

    private DriverPreferencesDTO driverPreferencesDTO;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectedServiceDTO {
        @NotNull(message = "Service type must not be null")
        private ServiceType serviceType;
        @NotNull(message = "Service option must not be null")
        private ServiceOption serviceOption;
        @NotNull(message = "Booking type must not be null")
        private BookingType bookingType;
        @NotNull(message = "Service category must not be null")
        private ServiceCategory serviceCategory;
        @NotNull(message = "Schedule type must not be null")
        private ScheduleType scheduleType;
        @NotNull(message = "Trip type must not be null")
        private TripType tripType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TripDetailsDTO {
        @NotNull(message = "Pickup location must not be null")
        private LocationDTO pickup;
        @NotNull(message = "Drop off location must not be null")
        private LocationDTO dropOff;
        private List<LocationDTO> stoppages;
        @Positive(message = "Estimated distance must be positive")
        private BigDecimal estimatedDistanceKm;
        @Positive(message = "Estimated duration must be positive")
        private Integer estimatedDurationMinutes;
        @Positive(message = "Pickup ETA must be positive")
        private Integer pickupEtaMinutes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationDTO {
        @NotNull(message = "Latitude must not be null")
        private BigDecimal latitude;
        @NotNull(message = "Longitude must not be null")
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
        @Positive(message = "Suggested fare must be positive")
        private BigDecimal suggestedFare;
        @Positive(message = "Minimum fare must be positive")
        private BigDecimal minFare;
        @Positive(message = "Maximum fare must be positive")
        private BigDecimal maxFare;
        @NotBlank(message = "Currency must not be blank")
        private String currency;
        @Positive(message = "Surge multiplier must be positive")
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
        @NotBlank(message = "Driver ID must not be blank")
        private String driverId;
        private String driverName;
        private String driverPhone;
        private VehicleInfoDTO vehicleInfo;
        private LocationDTO currentLocation;
        @DecimalMin(value = "0.0", inclusive = true, message = "Rating must be non-negative")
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
        @Positive(message = "Auto accept max fare must be positive")
        private BigDecimal autoAcceptMaxFare;
        @Positive(message = "Driver selected max fare must be positive")
        private BigDecimal driverSelectedMaxFare;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BidConfigurationDTO {
        @Min(value = 15, message = "Bid timeout must be at least 15 seconds")
        private Integer bidTimeoutSeconds = 45;
        @Min(value = 1, message = "Max counter bids must be at least 1")
        private Integer maxCounterBids = 3;
        private boolean allowDriverNegotiation = true;
        @Positive(message = "Minimum bid amount must be positive")
        private BigDecimal minBidAmount;
        @Positive(message = "Maximum bid amount must be positive")
        private BigDecimal maxBidAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DriverPreferencesDTO {
        private ServiceType preferredVehicleType;
        private boolean acRequired;
        private boolean femaleDriverPreferred;
        private String paymentMethod;
    }
}
