package com.technonext.ridesharing.biddingservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;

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
        private BigDecimal initialFare;
        private Location pickup;
        private Location destination;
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
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class User {
        private String participantId;
        private String fullName;
        private Double rating;
        private String role;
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
    }
}
