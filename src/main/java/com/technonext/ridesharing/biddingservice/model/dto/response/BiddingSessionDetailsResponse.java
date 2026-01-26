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
    private Instant sessionTimeoutAt;
    private Integer duration;
    private Instant createdAt;
    private Boolean autoAcceptEnabled;
    private BigDecimal autoAcceptPrice;

    //Todo: Make a separate object
    private BigDecimal initialFare;
    private BigDecimal maxFare;
    private BigDecimal minFare;
    private String increaseSteps;
    private String decreaseSteps;
    private String currency;

    private TripDetails tripDetails;
    private Location pickup;
    private Location destination;
    private List<Location> stoppages;
    private User user;
    private List<Driver> drivers;
    private List<BidDetails> bids;
    private String selectedDriverId;
    private BigDecimal finalAgreedFare;
    private String selectionMethod;

    // ---------------- Nested DTOs ----------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TripDetails {
        private String tripId;
        private String clientTripRequestId;
        private String tripSearchId;
        private String seatCapacity;
        private String displayName;
        private String description;
        private List<String> tags;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {
        private Double latitude;
        private Double longitude;
        private String address;
        private Integer stoppageOrder;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class User {
        private String participantId;
        private String fullName;
        private String mobileNumber;
        private Double rating;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Driver {
        private String participantId;
        private String fullName;
        private String mobileNumber;
        private Double rating;
        private String profilePicturePath;
        private Double currentLatitude;
        private Double currentLongitude;
        private String totalRide;
        private Vehicle assignedVehicle;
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
        private Instant bidTimeoutAt;  // ⭐ NEW: When this bid expires (user's turn to respond)

        private Double distanceToPickUp;
        private Integer timeToPickUp;
        private Double pickUpToDropOffDistance;
        private Integer pickUpToDropOffTime;
    }
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Vehicle {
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
