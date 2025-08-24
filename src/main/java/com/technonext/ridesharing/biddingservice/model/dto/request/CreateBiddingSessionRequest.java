package com.technonext.ridesharing.biddingservice.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBiddingSessionRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Pickup location is required")
    private String pickupLocation;

    @NotBlank(message = "Drop location is required")
    private String dropLocation;

    @NotNull(message = "Initial fare is required")
    private BigDecimal initialFare;

    @NotBlank(message = "Ride type is required")
    private String rideType; // e.g. CAR, BIKE, CNG, WALKER, DELIVERY

    private Integer expiryMinutes; // optional, defaults to 10 if null
}
