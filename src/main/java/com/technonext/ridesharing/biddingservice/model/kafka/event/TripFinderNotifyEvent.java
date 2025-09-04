package com.technonext.ridesharing.biddingservice.model.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripFinderNotifyEvent {
    private String participantId;
    private String participantType;
    private String acceptedDriverId;
    private String tripRequestId;
    private String status;
}
