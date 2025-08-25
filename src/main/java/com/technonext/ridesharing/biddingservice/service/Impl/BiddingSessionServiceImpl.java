package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.CancelBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.ExtendBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.CancelBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ExtendBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BiddingSessionServiceImpl implements BiddingSessionService {

    @Override
    public BiddingSessionResponse createBiddingSession(BiddingSessionRequest request) throws BiddingException {
        // TO:DO
        return null;
    }

    @Override
    public BiddingSessionDetailsResponse getBiddingSessionDetails(String sessionId, String participantId) throws BiddingException {
        // TO:DO
        return null;
    }

    @Override
    public CancelBiddingSessionResponse cancelBiddingSession(String sessionId, CancelBiddingSessionRequest request) throws BiddingException {
        // TO:DO
        return null;
    }

    @Override
    public ExtendBiddingSessionResponse extendBiddingSession(String sessionId, ExtendBiddingSessionRequest request) throws BiddingException {
        // TO:DO
        return null;
    }
}
