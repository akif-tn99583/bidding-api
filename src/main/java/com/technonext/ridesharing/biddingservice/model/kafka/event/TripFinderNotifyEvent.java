package com.technonext.ridesharing.biddingservice.model.kafka.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripFinderNotifyEvent {

    @JsonProperty("participant_id")
    private String participantId;
    @JsonProperty("participant_type")
    private String participantType;
    @JsonProperty("accepted_driver_id")
    private String acceptedDriverId;
    @JsonProperty("trip_request_id")
    private String tripRequestId;
    @JsonProperty("final_agreed_fare")
    private Double finalAgreedFare;
    @JsonProperty("status")
    private String status;
}
