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
public class ExtendBiddingSessionResponse {
    private String sessionId;
    private Instant oldTimeoutAt;
    private Instant newTimeoutAt;
    private Integer additionalMinutes;
    private String message;
}
