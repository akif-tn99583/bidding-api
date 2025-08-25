package com.technonext.ridesharing.biddingservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BiddingSessionDetailsResponse {

    private String sessionId;
    private String status;
    private Instant createdAt;
    private Instant sessionTimeoutAt;
    private String message;

    private Service service;
    private TripDetails tripDetails;
    private Fare fare;
    private User user;
    private List<Driver> drivers;
    private UserPreference userPreference;
    private Location pickup;
    private Location destination;
    private List<Location> stoppages;
    private BiddingConfig biddingConfig;

    private List<BidDetails> bids;
    private String selectedDriverId;
    private BigDecimal finalAgreedFare;
    private String selectionMethod;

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

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BidDetails {
        private String bidId;
        private String fromParticipantId;
        private String toParticipantId;
        private BigDecimal amount;
        private String message;
        private String status;
        private Integer estimatedArrivalMinutes;
        private Instant createdAt;
        private String fromParticipantName;
    }
}
