package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;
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
    public List<ActiveBidsResponse> getActiveBids(String participantId) {
        // TODO: implement fetching active bids
        return null;
    }

    @Override
    public BidResponse createBid(String participantId, BidRequest request) throws BiddingException {
        // TODO: implement fetching active bids
        return null;
    }

    @Override
    public BidResponse actOnBid(String bidId, String participantId, BidActionRequest request) throws BiddingException {
        // TODO: implement fetching active bids
        return null;
    }
}
