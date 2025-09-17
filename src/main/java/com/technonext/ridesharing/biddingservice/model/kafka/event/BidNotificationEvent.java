package com.technonext.ridesharing.biddingservice.model.kafka.event;

import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidNotificationEvent {
    private String sessionId;
    private String recipient; // driverId to send notification to
    private String eventType; // BID_UPDATED, NEW_SESSION_AVAILABLE, SESSION_COMPLETED, etc.
    private ActiveBidsResponse payload; // Full active bids for driver
}