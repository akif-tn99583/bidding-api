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
public class RiderAutoAcceptDisabledDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String riderId;

    private String reason; // USER_PREFERENCE, WANT_TO_REVIEW, BUDGET_CHANGE

    private LocalDateTime disabledAt;
}