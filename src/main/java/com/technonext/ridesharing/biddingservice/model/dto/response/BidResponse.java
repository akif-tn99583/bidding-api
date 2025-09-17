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
public class BidResponse {

    private String bidId;
    private String sessionId;
    private String fromParticipantId;
    private String toParticipantId;
    private BigDecimal amount;
    private String message;
    private String status;
    private Instant createdAt;
    private boolean autoAcceptTriggered;
    private String autoAcceptMessage;
}
