package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingResponse;


import java.util.List;

public interface BiddingService {

    // =============================
    // Bid methods
    // =============================

    List<BiddingResponse> getActiveBids(String participantId);

    BiddingResponse createBid(String participantId, BidRequest request);

    BiddingResponse performBidAction(String bidId, String participantId, BidActionRequest request);
}
