package com.technonext.ridesharing.biddingservice.model.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BiddingSessionRequest {

    @NotNull
    private Service service;

    @NotNull
    private TripDetails tripDetails;

    @NotNull
    private Fare fare;

    @NotNull
    private User user;

    private List<Driver> drivers;

    private UserPreference userPreference;

    @NotNull
    private Location pickup;

    @NotNull
    private Location destination;

    private List<Location> stoppages;

    private BiddingConfig biddingConfig;

    // ------------------ Nested DTOs ------------------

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
        private boolean biddingAllowed;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Fare {
        private BigDecimal actualSuggestedFare;
        private BigDecimal suggestedFare;
        private BigDecimal offeredFare;
        private BigDecimal maxFare;
        private BigDecimal minFare;
        private String increaseSteps; // e.g. "5%"
        private String decreaseSteps; // e.g. "5%"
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
        private double rating;
        private String role;
        private double currentLatitude;
        private double currentLongitude;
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
        private double rating;
        private String role;
        private double currentLatitude;
        private double currentLongitude;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserPreference {
        private boolean autoAccept;
        private BigDecimal preferredFare;
        private String preferredFareCurrency;
        private boolean biddingEnabled;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {
        private double latitude;
        private double longitude;
        private String address;
        private String category;
        private String source;
        private String accuracy;
        private String placeId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BiddingConfig {
        private int sessionTimeoutMinutes;
        private int participantTimeoutSeconds;
        private int maxCounterBids;
    }
}
