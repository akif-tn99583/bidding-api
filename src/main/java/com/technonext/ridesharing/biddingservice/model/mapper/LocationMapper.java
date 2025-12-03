package com.technonext.ridesharing.biddingservice.model.mapper;

import com.technonext.ridesharing.biddingservice.model.entity.SessionLocation;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class LocationMapper {

    public SessionLocation mapToSessionLocation(BiddingSessionRequest.Location locationDto) {
        return SessionLocation.builder()
                .id(UUID.randomUUID().toString())
                .latitude(locationDto.getLatitude())
                .longitude(locationDto.getLongitude())
                .address(locationDto.getAddress())
                .category(locationDto.getCategory())
                .source(locationDto.getSource())
                .accuracy(locationDto.getAccuracy())
                .placeId(locationDto.getPlaceId())
                .build();
    }

    public ActiveBidsResponse.Location mapToActiveBidsLocation(SessionLocation location) {
        return ActiveBidsResponse.Location.builder()
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .address(location.getAddress())
                .stoppageOrder(location.getStoppageOrder())
                .build();
    }

    public List<ActiveBidsResponse.Location> mapToActiveBidsLocations(List<SessionLocation> stoppages) {
        return stoppages.stream()
                .map(this::mapToActiveBidsLocation)
                .toList();
    }
}