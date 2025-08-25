package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingResponse;


import java.util.List;

public interface BiddingService {

    // =============================
    // Bid methods
    // =============================

    List<BiddingResponse> getActiveBids(String participantId) throws BiddingException;
}
