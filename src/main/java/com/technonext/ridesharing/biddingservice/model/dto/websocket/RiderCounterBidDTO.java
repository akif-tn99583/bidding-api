package com.technonext.ridesharing.biddingservice.model.dto.websocket;

import com.technonext.ridesharing.biddingservice.model.enums.CounterBidType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiderCounterBidDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String riderId;

    @NotNull
    private CounterBidDetailsDTO counterBidDetails;

    @NotNull
    private CounterBidType counterBidType;

    private Integer counterBidExpirySeconds;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CounterBidDetailsDTO {
        private String targetDriverId; // null for broadcast

        @Positive
        private BigDecimal counterFare;

        private String riderMessage;
        private List<String> additionalRequests;

        @Positive
        private Integer maxWaitTimeMinutes;
    }
}