package com.technonext.ridesharing.biddingservice.model.dto.internal;

import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AffectedSessionDto {
    private String sessionId;
    private String passengerId;
    private BiddingSessionDetailsResponse userDetails;
}