package com.technonext.ridesharing.biddingservice.model.kafka.command;

import com.technonext.ridesharing.biddingservice.model.dto.request.ExtendBiddingSessionRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtendSessionCommand {
    private String sessionId;
    private ExtendBiddingSessionRequest request;
}