package com.technonext.ridesharing.biddingservice.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BiddingSessionResponse {

    private String biddingId;
    private String bidInitiationId;
    private String tripSearchId;
    private BidStatus status;
    private String riderId;
    private List<SelectedDriverDTO> selectedDrivers;
    private LocalDateTime bidExpiryTime;
    private WebSocketChannelsDTO webSocketChannels;
    private AutoAcceptanceResultDTO autoAcceptanceResult;
    private String message;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SelectedDriverDTO {
        private String driverId;
        private String invitationStatus;
        private LocalDateTime invitationSentAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WebSocketChannelsDTO {
        private String riderChannel;
        private List<DriverChannelDTO> driverChannels;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DriverChannelDTO {
        private String driverId;
        private String channel;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AutoAcceptanceResultDTO {
        private boolean wasAutoAccepted;
        private AutoAcceptReason reason;
    }
}
