package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;
import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.TripDetails;
import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.enums.SelectionMethod;
import com.technonext.ridesharing.biddingservice.model.enums.SessionStatus;
import com.technonext.ridesharing.biddingservice.repository.BidOfferRepository;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import com.technonext.ridesharing.biddingservice.service.BiddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BiddingServiceImpl implements BiddingService {

    private final BidOfferRepository bidOfferRepository;
    private final BiddingSessionRepository biddingSessionRepository;

    @Override
    public List<ActiveBidsResponse> getActiveBids(String participantId) {
        log.info("Getting active bids for participant: {}", participantId);

        // Find all active sessions where this participant is a driver
        List<BiddingSession> activeSessions = biddingSessionRepository.findActiveSessionsByDriverId(participantId);

        List<ActiveBidsResponse.ActiveSession> activeSessionDtos = activeSessions.stream()
                .map(session -> {
                    TripDetails tripDetails = session.getTripDetails();

                    // Find current bid from this driver for this session
                    ActiveBidsResponse.CurrentBid currentBid = null;
                    List<BidOffer> driverBids = bidOfferRepository.findBySessionIdAndFromParticipantId(
                            session.getSessionId(), participantId);

                    if (!driverBids.isEmpty()) {
                        BidOffer latestBid = driverBids.getLast();
                        currentBid = ActiveBidsResponse.CurrentBid.builder()
                                .bidId(latestBid.getBidId())
                                .amount(latestBid.getAmount())
                                .message(latestBid.getMessage())
                                .status(latestBid.getStatus().name())
                                .createdAt(convertToInstant(latestBid.getCreatedAt()))
                                .build();
                    }

                    return ActiveBidsResponse.ActiveSession.builder()
                            .sessionId(session.getSessionId())
                            .tripId(tripDetails.getTripId())
                            .sessionTimeoutAt(convertToInstant(session.getSessionTimeoutAt()))
                            .initialFare(session.getInitialFare())
                            .pickup(ActiveBidsResponse.Location.builder()
                                    .latitude(tripDetails.getPickup().getLatitude())
                                    .longitude(tripDetails.getPickup().getLongitude())
                                    .address(tripDetails.getPickup().getAddress())
                                    .build())
                            .destination(ActiveBidsResponse.Location.builder()
                                    .latitude(tripDetails.getDestination().getLatitude())
                                    .longitude(tripDetails.getDestination().getLongitude())
                                    .address(tripDetails.getDestination().getAddress())
                                    .build())
                            .user(ActiveBidsResponse.User.builder()
                                    .participantId(tripDetails.getUserDetails().getParticipantId())
                                    .fullName(tripDetails.getUserDetails().getFullName())
                                    .rating(tripDetails.getUserDetails().getRating())
                                    .role(tripDetails.getUserDetails().getRole().name())
                                    .build())
                            .currentBid(currentBid)
                            .autoAcceptEnabled(session.isAutoAcceptEnabled())
                            .autoAcceptPrice(session.getAutoAcceptPrice())
                            .build();
                })
                .collect(Collectors.toList());

        return List.of(ActiveBidsResponse.builder()
                .activeSessions(activeSessionDtos)
                .build());
    }

    @Override
    @Transactional
    public BidResponse createBid(String participantId, BidRequest request) throws BiddingException {
        log.info("Creating bid for participant: {} on session: {}", participantId, request.getSessionId());

        // Validate session exists and is active
        BiddingSession session = findSessionById(request.getSessionId());
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new BiddingException("Session is not active",
                    BiddingSessionStatusDictionary.SESSION_ALREADY_ENDED.getStatusCode());
        }

        // Create bid offer
        BidOffer bidOffer = BidOffer.builder()
                .bidId(UUID.randomUUID().toString())
                .sessionId(request.getSessionId())
                .fromParticipantId(participantId)
                .toParticipantId(request.getToParticipantId())
                .amount(request.getAmount())
                .message(request.getMessage())
                .status(BidStatus.PENDING)
                .build();

        bidOffer = bidOfferRepository.save(bidOffer);

        // Check auto-accept logic
        boolean autoAcceptTriggered = checkAutoAccept(session, bidOffer);
        String autoAcceptMessage = autoAcceptTriggered ? "Auto-accept triggered" : null;

        return BidResponse.builder()
                .bidId(bidOffer.getBidId())
                .sessionId(bidOffer.getSessionId())
                .fromParticipantId(bidOffer.getFromParticipantId())
                .toParticipantId(bidOffer.getToParticipantId())
                .amount(bidOffer.getAmount())
                .message(bidOffer.getMessage())
                .status(bidOffer.getStatus().name())
                .createdAt(convertToInstant(bidOffer.getCreatedAt()))
                .autoAcceptTriggered(autoAcceptTriggered)
                .autoAcceptMessage(autoAcceptMessage)
                .build();
    }

    @Override
    @Transactional
    public BidResponse actOnBid(String bidId, String participantId, BidActionRequest request) throws BiddingException {
        log.info("Performing bid action: {} on bid: {} by participant: {}", request.getAction(), bidId, participantId);

        BidOffer bidOffer = findBidById(bidId);

        // Validate participant can act on this bid
        if (!bidOffer.getToParticipantId().equals(participantId)) {
            throw new BiddingException("Participant not authorized to act on this bid",
                    BiddingStatusDictionary.BID_ACTION_NOT_ALLOWED.getStatusCode());
        }

        switch (request.getAction().toUpperCase()) {
            case "ACCEPT":
                bidOffer.setStatus(BidStatus.ACCEPTED);
                // Complete session with manual acceptance
                completeSessionWithManualAccept(findSessionById(bidOffer.getSessionId()), bidOffer);
                break;
            case "REJECT":
                bidOffer.setStatus(BidStatus.REJECTED);
                break;
            case "COUNTER":
                bidOffer.setStatus(BidStatus.REJECTED);
                // Create counter bid
                createCounterBid(bidOffer, request, participantId);
                break;
            default:
                throw new BiddingException("Invalid bid action: " + request.getAction(),
                        BiddingStatusDictionary.BID_ACTION_NOT_ALLOWED.getStatusCode());
        }

        bidOffer = bidOfferRepository.save(bidOffer);

        return BidResponse.builder()
                .bidId(bidOffer.getBidId())
                .sessionId(bidOffer.getSessionId())
                .fromParticipantId(bidOffer.getFromParticipantId())
                .toParticipantId(bidOffer.getToParticipantId())
                .amount(bidOffer.getAmount())
                .message(bidOffer.getMessage())
                .status(bidOffer.getStatus().name())
                .createdAt(convertToInstant(bidOffer.getCreatedAt()))
                .autoAcceptTriggered(false)
                .autoAcceptMessage(null)
                .build();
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

    private boolean checkAutoAccept(BiddingSession session, BidOffer bidOffer) {
        if (!session.isAutoAcceptEnabled()) {
            return false;
        }

        if (session.getAutoAcceptPrice() != null &&
                bidOffer.getAmount().compareTo(session.getAutoAcceptPrice()) <= 0) {

            log.info("Auto-accept triggered for bid: {} with amount: {}", bidOffer.getBidId(), bidOffer.getAmount());

            // Complete the auto-accept workflow
            completeSessionWithAutoAccept(session, bidOffer);
            return true;
        }

        return false;
    }

    private void completeSessionWithAutoAccept(BiddingSession session, BidOffer bidOffer) {
        // Update bid status to accepted
        bidOffer.setStatus(BidStatus.ACCEPTED);
        bidOfferRepository.save(bidOffer);

        // Complete the session
        session.setStatus(SessionStatus.COMPLETED);
        session.setSelectedDriverId(bidOffer.getFromParticipantId());
        session.setFinalAgreedFare(bidOffer.getAmount());
        session.setSelectionMethod(SelectionMethod.AUTO_ACCEPT);
        session.setCompletedAt(LocalDateTime.now());

        biddingSessionRepository.save(session);

        log.info("Session {} completed via auto-accept with driver {} at fare {}",
                session.getSessionId(), session.getSelectedDriverId(), session.getFinalAgreedFare());
    }

    private void completeSessionWithManualAccept(BiddingSession session, BidOffer bidOffer) {
        // Complete the session with manual selection
        session.setStatus(SessionStatus.COMPLETED);
        session.setSelectedDriverId(bidOffer.getFromParticipantId());
        session.setFinalAgreedFare(bidOffer.getAmount());
        session.setSelectionMethod(SelectionMethod.MANUAL_ACCEPT);
        session.setCompletedAt(LocalDateTime.now());

        biddingSessionRepository.save(session);

        log.info("Session {} completed via manual accept with driver {} at fare {}",
                session.getSessionId(), session.getSelectedDriverId(), session.getFinalAgreedFare());
    }

    private void createCounterBid(BidOffer originalBid, BidActionRequest request, String participantId) {
        // Create counter bid
        BidOffer counterBid = BidOffer.builder()
                .bidId(UUID.randomUUID().toString())
                .sessionId(originalBid.getSessionId())
                .fromParticipantId(participantId) // Person making counter
                .toParticipantId(originalBid.getFromParticipantId()) // Original bidder
                .amount(request.getCounterAmount())
                .message(request.getMessage())
                .status(BidStatus.PENDING)
                .build();

        bidOfferRepository.save(counterBid);

        log.info("Counter bid created: {} for session: {} with amount: {}",
                counterBid.getBidId(), counterBid.getSessionId(), counterBid.getAmount());
    }

    private Instant convertToInstant(java.time.LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant() : null;
    }
}