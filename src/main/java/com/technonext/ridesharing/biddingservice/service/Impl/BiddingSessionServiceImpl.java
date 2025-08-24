package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.CreateBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BiddingSessionServiceImpl implements BiddingSessionService {

    @Override
    public BiddingSessionResponse createBiddingSession(CreateBiddingSessionRequest request) throws BiddingException {
        try {

            return null;

        } catch (Exception e) {
            throw new BiddingException(
                    BiddingSessionStatusDictionary.SESSION_CREATION_FAILED.getMessage(),
                    BiddingSessionStatusDictionary.SESSION_CREATION_FAILED.getStatusCode()
            );
        }
    }
}
