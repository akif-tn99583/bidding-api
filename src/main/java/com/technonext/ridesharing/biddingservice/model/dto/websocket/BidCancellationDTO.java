package com.technonext.ridesharing.biddingservice.model.dto.websocket;

import com.technonext.ridesharing.biddingservice.model.enums.CancellationReason;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidCancellationDTO {

    @NotNull
    private String biddingId;

    @NotNull
    private String cancelledBy; // rider or driver ID

    @NotNull
    private CancellationReason cancellationReason;

    private String additionalNotes;
}
