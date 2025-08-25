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
public class BiddingResponse {

    private String bidId;
    private String sessionId;
    private String participantId;
    private BigDecimal amount;
    private String currency;
    private String status;     // e.g. PENDING, ACCEPTED, REJECTED, COUNTERED, CANCELLED
    private Instant createdAt;
    private Instant updatedAt;
}
