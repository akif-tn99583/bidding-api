package com.technonext.ridesharing.biddingservice.model.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiderBidSelectionDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String riderId;

    @NotNull
    private String selectedDriverId;

    private String selectionReason; // BEST_FARE, FASTEST_ARRIVAL, HIGHEST_RATING, MANUAL_CHOICE

    @Positive
    private BigDecimal finalAgreedFare;

    private String specialInstructions;
    private String paymentMethod;
    private LocalDateTime selectedAt;
}