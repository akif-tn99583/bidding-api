package com.technonext.ridesharing.biddingservice.model.dto.websocket;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverBidWithdrawnDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String driverId;

    private String withdrawalReason; // EMERGENCY, VEHICLE_ISSUE, LOCATION_CHANGED, OTHER

    private String message;

    private LocalDateTime withdrawnAt;
}