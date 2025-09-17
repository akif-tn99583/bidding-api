package com.technonext.ridesharing.biddingservice.model.kafka.event;

import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionCreatedEvent {
    private String sessionId;
    private BiddingSessionResponse response;
}