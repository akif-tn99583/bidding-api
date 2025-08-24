package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.CreateBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;

public interface BiddingSessionService {
    BiddingSessionResponse createBiddingSession(CreateBiddingSessionRequest request) throws BiddingException;
}

