package com.technonext.ridesharing.biddingservice.model.kafka.command;

import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddDriversCommand {
    private String sessionId;
    private List<BiddingSessionRequest.Driver> drivers;
}