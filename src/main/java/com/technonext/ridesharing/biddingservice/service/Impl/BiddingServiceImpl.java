package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingResponse;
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
}
