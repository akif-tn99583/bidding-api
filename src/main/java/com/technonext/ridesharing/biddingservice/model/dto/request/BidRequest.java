package com.technonext.ridesharing.biddingservice.model.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidRequest {

    private String sessionId;
    private String toParticipantId;
    private BigDecimal amount;
    private String message;
    private Integer estimatedArrivalMinutes;
}
