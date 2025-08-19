package com.technonext.ridesharing.biddingservice.model.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiderBidTimeoutExtensionDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String riderId;

    @Positive
    private Integer additionalSeconds;

    private String reason; // WAITING_FOR_MORE_BIDS, NEED_MORE_TIME, EVALUATING_OPTIONS

    private LocalDateTime requestedAt;
}