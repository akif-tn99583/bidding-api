package com.technonext.ridesharing.biddingservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelBiddingSessionResponse {
    private String sessionId;
    private String status;
    private String cancellationReason;
    private Instant cancelledAt;
    private String message;
}

