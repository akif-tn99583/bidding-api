package com.technonext.ridesharing.biddingservice.model.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiderBiddingTimeoutExtendDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String riderId;

    @Positive
    private Integer additionalSeconds;

    private String reason; // MORE_DRIVERS_EXPECTED, RIDER_REQUEST, SYSTEM_DELAY
}