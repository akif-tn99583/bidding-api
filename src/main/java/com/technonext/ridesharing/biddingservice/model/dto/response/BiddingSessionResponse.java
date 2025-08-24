package com.technonext.ridesharing.biddingservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BiddingSessionResponse {

    private Long sessionId;

    private String userId;

    private String pickupLocation;

    private String dropLocation;

    private BigDecimal initialFare;

    private String rideType; // e.g. CAR, BIKE, CNG, WALKER, DELIVERY

    private String status; // ACTIVE, ENDED, EXPIRED

    private Instant createdAt;

    private Instant expiresAt;
}
