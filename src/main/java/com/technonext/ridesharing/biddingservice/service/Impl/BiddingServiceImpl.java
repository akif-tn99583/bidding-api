package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;
import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.enums.BidAction;
import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.repository.BidOfferRepository;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import com.technonext.ridesharing.biddingservice.service.BiddingService;
import com.technonext.ridesharing.biddingservice.service.mapper.BidMapper;
import com.technonext.ridesharing.biddingservice.service.mapper.BiddingSessionMapper;
import com.technonext.ridesharing.biddingservice.service.util.DateTimeService;
import com.technonext.ridesharing.biddingservice.service.validation.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BiddingServiceImpl implements BiddingService {

    private final BidOfferRepository bidOfferRepository;
    private final BiddingSessionRepository biddingSessionRepository;

    // Clean mappers and services
    private final BidMapper bidMapper;
    private final BiddingSessionMapper biddingSessionMapper;
    private final DateTimeService dateTimeService;
    private final ValidationService validationService;

    @Override
    public List<ActiveBidsResponse> getActiveBids(String participantId) {
        log.info("Getting active bids for participant: {}", participantId);

        List<BiddingSession> activeSessions = biddingSessionRepository.findActiveSessionsByDriverId(participantId);

        return Collections.singletonList(bidMapper.buildActiveBidsResponse(activeSessions, participantId));
    }

    @Override
    @Transactional
    public BidResponse actOnBid(String bidId, String participantId, BidActionRequest request) throws BiddingException {
        log.info("Acting on bid: {} by participant: {} with action: {}", bidId, participantId, request.getAction());

        BidOffer bidOffer = findBidById(bidId);
        ParticipantRole participantRole = validationService.validateParticipantAuthorization(bidOffer, participantId, "act on");

        BidAction action = BidAction.valueOf(request.getAction().toUpperCase());
        updateBidStatus(bidOffer, participantId, action, request);

        bidOfferRepository.save(bidOffer);

        boolean sessionCompleted = checkAndCompleteSession(bidOffer);

        return bidMapper.buildBidResponse(bidOffer, participantId, sessionCompleted, false);
    }

    private void updateBidStatus(BidOffer bidOffer, String participantId, BidAction action, BidActionRequest request) throws BiddingException {
        boolean isUser = bidOffer.getUserId().equals(participantId);

        switch (action) {
            case ACCEPT -> setBidStatus(bidOffer, isUser, BidStatus.ACCEPTED);
            case REJECT -> setBidStatus(bidOffer, isUser, BidStatus.REJECTED);
            case COUNTER -> handleCounterBid(bidOffer, request);
        }
    }

    private void setBidStatus(BidOffer bidOffer, boolean isUser, BidStatus status) {
        if (isUser) {
            bidOffer.setUserStatus(status);
        } else {
            bidOffer.setDriverStatus(status);
        }
    }

    private void handleCounterBid(BidOffer bidOffer, BidActionRequest request) throws BiddingException {
        validationService.validateCounterBidRequest(request.getCounterAmount());
        bidOffer.setAmount(request.getCounterAmount());
        bidOffer.setMessage(request.getMessage());
        bidOffer.setUserStatus(BidStatus.PENDING);
        bidOffer.setDriverStatus(BidStatus.PENDING);
    }

    private boolean checkAndCompleteSession(BidOffer bidOffer) throws BiddingException {
        if (bidOffer.getUserStatus() == BidStatus.ACCEPTED &&
                bidOffer.getDriverStatus() == BidStatus.ACCEPTED) {
            BiddingSession session = findSessionById(bidOffer.getSessionId());
            validationService.validateSessionIsActive(session, "complete");

            biddingSessionMapper.updateSessionForCompletion(session, bidOffer, dateTimeService.getCurrentDateTime());
            biddingSessionRepository.save(session);

            log.info("Session {} completed with driver {} at fare {}",
                    session.getSessionId(), session.getSelectedDriverId(), session.getFinalAgreedFare());
            return true;
        }
        return false;
    }


    private BiddingSession findSessionById(String sessionId) throws BiddingException {
        return biddingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new BiddingException("Session not found: " + sessionId,
                        BiddingSessionStatusDictionary.SESSION_NOT_FOUND.getStatusCode()));
    }

    private BidOffer findBidById(String bidId) throws BiddingException {
        return bidOfferRepository.findById(bidId)
                .orElseThrow(() -> new BiddingException("Bid not found: " + bidId,
                        BiddingStatusDictionary.BID_NOT_FOUND.getStatusCode()));
    }
}