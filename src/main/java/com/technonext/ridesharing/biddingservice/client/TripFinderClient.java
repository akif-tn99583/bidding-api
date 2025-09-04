package com.technonext.ridesharing.biddingservice.client;

import com.technonext.ridesharing.biddingservice.model.kafka.event.TripFinderNotifyEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "trip-finder-service",
        url = "${feign.client.trip-finder}"
)
public interface TripFinderClient {

    @PostMapping("/api/v1/trip/request/participant-status")
    TripFinderNotifyEvent updateParticipantStatus(@RequestBody TripFinderNotifyEvent request);
}