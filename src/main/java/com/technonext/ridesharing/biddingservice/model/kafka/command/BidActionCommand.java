package com.technonext.ridesharing.biddingservice.model.kafka.command;

import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidActionCommand {
    private String bidId;
    private String participantId;
    private BidActionRequest request;
}