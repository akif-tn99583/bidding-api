package com.technonext.ridesharing.biddingservice.model.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BiddingStartedForRiderMessage {

    private String biddingId;
    private String riderId;
    private Integer driversInvited;
    private Integer timeoutSeconds;
    private LocalDateTime expiresAt;
    private boolean autoAcceptEnabled;
    private BigDecimal autoAcceptMaxFare;
    private String message;
}

