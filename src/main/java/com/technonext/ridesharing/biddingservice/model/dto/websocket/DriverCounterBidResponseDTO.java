package com.technonext.ridesharing.biddingservice.model.dto.websocket;

import com.technonext.ridesharing.biddingservice.model.enums.BidResponseType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverCounterBidResponseDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String driverId;

    @NotNull
    private CounterBidResponseDTO counterBidResponse;

    private LocalDateTime responseTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CounterBidResponseDTO {
        @NotNull
        private BidResponseType responseType;

        private BigDecimal finalFare;
        private String driverMessage;
        private Integer estimatedArrivalMinutes;
        private List<String> additionalCommitments;
    }
}