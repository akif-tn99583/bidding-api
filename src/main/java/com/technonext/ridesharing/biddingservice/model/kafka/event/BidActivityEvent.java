package com.technonext.ridesharing.biddingservice.model.kafka.event;

import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidActivityEvent {
    private String sessionId;
    private String bidId;
    private String participantId;
    private String action; // ACCEPT, REJECT, COUNTER
    private BidResponse response;
}