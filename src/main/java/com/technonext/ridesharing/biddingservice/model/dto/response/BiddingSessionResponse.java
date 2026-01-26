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
public class BiddingSessionResponse {

    private String sessionId;
    private String status;
    private Instant createdAt;
    private Instant sessionTimeoutAt;
    private Integer duration;
    private String message;
}
