package com.technonext.ridesharing.biddingservice.model.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CounterBidRequestToDriverMessage {

    private String biddingId;
    private String driverId;
    private RiderCounterOfferMessage riderCounterOffer;
    private OriginalBidMessage originalBid;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RiderCounterOfferMessage {
        private BigDecimal proposedFare;
        private String riderMessage;
        private LocalDateTime counterBidExpiresAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OriginalBidMessage {
        private BigDecimal yourProposedFare;
        private Integer yourEta;
    }
}
