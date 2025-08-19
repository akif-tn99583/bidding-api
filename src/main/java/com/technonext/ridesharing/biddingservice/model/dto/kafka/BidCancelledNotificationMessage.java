package com.technonext.ridesharing.biddingservice.model.dto.kafka;

import com.technonext.ridesharing.biddingservice.model.enums.CancellationReason;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidCancelledNotificationMessage {

    private String biddingId;
    private List<String> affectedDriverIds;
    private String riderId;
    private CancellationReason cancellationReason;
    private String message;
    private LocalDateTime cancelledAt;
}