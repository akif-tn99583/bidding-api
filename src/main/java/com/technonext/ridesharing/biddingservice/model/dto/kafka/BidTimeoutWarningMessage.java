package com.technonext.ridesharing.biddingservice.model.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidTimeoutWarningMessage {

    private String biddingId;
    private String recipientId; // driver or rider ID
    private String recipientType; // DRIVER or RIDER
    private Integer secondsRemaining;
    private String message;
    private BestBidMessage currentBestBid; // for riders
    private AutoAcceptSuggestionMessage autoAcceptSuggestion; // for riders

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BestBidMessage {
        private String driverId;
        private BigDecimal proposedFare;
        private String driverName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AutoAcceptSuggestionMessage {
        private boolean willAutoAccept;
        private String reason;
    }
}