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
public class ActiveBidsResponse {

    private List<ActiveSession> activeSessions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActiveSession {
        private String sessionId;
        private String tripId;
        private Instant sessionTimeoutAt;
        private Instant createdAt;
        private Integer duration;

        //Todo: Make a separate object
        private BigDecimal initialFare;
        private BigDecimal maxFare;
        private BigDecimal minFare;
        private String increaseSteps;
        private String decreaseSteps;
        private String currency;

        private Location pickup;
        private Location destination;
        private List<Location> stoppages;
        private User user;
        private CurrentBid currentBid;
        private boolean autoAcceptEnabled;
        private BigDecimal autoAcceptPrice;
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
        private String profilePicturePath;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CurrentBid {
        private String bidId;
        private BigDecimal amount;
        private String message;
        private String status;
        private Instant createdAt;

        private Double distanceToPickUp;
        private Integer timeToPickUp;
        private Double pickUpToDropOffDistance;
        private Integer pickUpToDropOffTime;
    }
}
