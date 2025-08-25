package com.technonext.ridesharing.biddingservice.service.impl;

import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.CreateBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.service.BiddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class BiddingServiceImpl implements BiddingService {
    // =============================
    // Bid methods
    // =============================

    @Override
    public List<BiddingResponse> getActiveBids(String participantId) {
        // TODO: implement fetching active bids
        return null;
    }

    @Override
    public BiddingResponse createBid(String participantId, BidRequest request) {
        // TODO: implement bid creation
        return null;
    }

    @Override
    public BiddingResponse performBidAction(String bidId, String participantId, BidActionRequest request) {
        // TODO: implement bid action logic (accept, reject, counter, cancel)
        return null;
    }
}
