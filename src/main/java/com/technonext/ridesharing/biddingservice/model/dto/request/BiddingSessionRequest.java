package com.technonext.ridesharing.biddingservice.model.dto.request;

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
public class BiddingSessionRequest {

    private Service service;
    private TripDetails tripDetails;
    private Fare fare;
    private User user;
    private List<Driver> drivers;
    private Location pickup;
    private Location destination;
    private Location drop;
    private List<Location> stoppages;
    private BiddingConfig biddingConfig;

    // ---------------- Nested DTOs ----------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Service {
        private String serviceType;
        private String serviceOption;
        private String bookingType;
        private String serviceCategory;
        private String tripType;
        private String scheduleType;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TripDetails {
        private String tripId;
        private String clientTripRequestId;
        private String tripSearchId;
        private String batchNumber;
        private String seatCapacity;
        private String displayName;
        private String description;
        private List<String> tags;
        private Boolean biddingEnabled;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Fare {
        private BigDecimal actualSuggestedFare;
        private BigDecimal suggestedFare;
        private BigDecimal maxFare;
        private BigDecimal minFare;
        private String increaseSteps;
        private String decreaseSteps;
        private String currency;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class User {
        private String participantId;
        private String fullName;
        private String mobileNumber;
        private String profilePicturePath;
        private Double rating;
        private Double currentLatitude;
        private Double currentLongitude;
        private Boolean biddingEnabled;
        private UserPreference userPreference;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserPreference {
        private Boolean autoAccept;
        private BigDecimal preferredFare;
        private String preferredFareCurrency;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Driver {
        private String participantId;
        private String fullName;
        private String mobileNumber;
        private String profilePicturePath;
        private Double rating;
        private Double currentLatitude;
        private Double currentLongitude;
        private Boolean biddingEnabled;
        private Double driverDistanceToPickUp;
        private Integer driverTimeToPickUp;
        private Double pickUpToDropOffDistance;
        private Integer pickUpToDropOffTime;
        private String totalRide;
        private VehicleDTO assignedVehicle;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {
        private Double latitude;
        private Double longitude;
        private String address;
        private String category;
        private String source;
        private String accuracy;
        private String placeId;
        private Integer stoppageOrder;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BiddingConfig {
        private Integer sessionTimeoutMinutes;
        private Integer participantTimeoutSeconds;
        private Integer maxCounterBids;
    }
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class VehicleDTO {
        private String serviceType;
        private String serviceOption;
        private String name;
        private String model;
        private String brand;
        private Integer year;
        private String color;
        private String numberPlate;
    }
}
