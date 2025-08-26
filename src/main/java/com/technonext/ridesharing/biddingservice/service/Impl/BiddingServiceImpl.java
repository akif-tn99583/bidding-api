package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.service.BiddingService;
import com.technonext.ridesharing.biddingservice.repository.BidOfferRepository;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.enums.SessionStatus;
import com.technonext.ridesharing.biddingservice.model.enums.SelectionMethod;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingStatusDictionary;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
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
                    // Find the bid for this driver in this session
                    List<BidOffer> driverBids = bidOfferRepository.findBySessionIdAndDriverId(
                            session.getSessionId(), participantId);

                    ActiveBidsResponse.CurrentBid currentBid = null;
                    if (!driverBids.isEmpty()) {
                        BidOffer bid = driverBids.getFirst(); // Should only be one per driver-session
                        currentBid = ActiveBidsResponse.CurrentBid.builder()
                                .bidId(bid.getBidId())
                                .amount(bid.getAmount())
                                .message(bid.getMessage())
                                .status(bid.getUserStatus().name())
                                .createdAt(convertToInstant(bid.getCreatedAt()))
                                .build();
                    }

                    return ActiveBidsResponse.ActiveSession.builder()
                            .sessionId(session.getSessionId())
                            .tripId(session.getTripDetails().getTripId())
                            .sessionTimeoutAt(convertToInstant(session.getSessionTimeoutAt()))
                            .initialFare(session.getInitialFare())
                            .pickup(ActiveBidsResponse.Location.builder()
                                    .latitude(session.getTripDetails().getPickup().getLatitude())
                                    .longitude(session.getTripDetails().getPickup().getLongitude())
                                    .address(session.getTripDetails().getPickup().getAddress())
                                    .build())
                            .destination(ActiveBidsResponse.Location.builder()
                                    .latitude(session.getTripDetails().getDestination().getLatitude())
                                    .longitude(session.getTripDetails().getDestination().getLongitude())
                                    .address(session.getTripDetails().getDestination().getAddress())
                                    .build())
                            .user(ActiveBidsResponse.User.builder()
                                    .participantId(session.getTripDetails().getUserDetails().getParticipantId())
                                    .fullName(session.getTripDetails().getUserDetails().getFullName())
                                    .rating(session.getTripDetails().getUserDetails().getRating())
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
    public BidResponse actOnBid(String bidId, String participantId, BidActionRequest request) throws BiddingException {
        log.info("Acting on bid: {} by participant: {} with action: {}", bidId, participantId, request.getAction());

        BidOffer bidOffer = findBidById(bidId);

        // Determine if participant is user or driver
        boolean isUser = bidOffer.getUserId().equals(participantId);
        boolean isDriver = bidOffer.getDriverId().equals(participantId);

        if (!isUser && !isDriver) {
            throw new BiddingException("Participant not authorized to act on this bid",
                    BiddingStatusDictionary.BID_ACTION_NOT_ALLOWED.getStatusCode());
        }

        // Update bid based on action
        switch (request.getAction().toUpperCase()) {
            case "ACCEPT":
                if (isUser) {
                    bidOffer.setUserStatus(BidStatus.ACCEPTED);
                } else {
                    bidOffer.setDriverStatus(BidStatus.ACCEPTED);
                }
                break;
            case "REJECT":
                if (isUser) {
                    bidOffer.setUserStatus(BidStatus.REJECTED);
                } else {
                    bidOffer.setDriverStatus(BidStatus.REJECTED);
                }
                break;
            case "COUNTER":
                // Update amount and set status to pending for other party
                bidOffer.setAmount(request.getCounterAmount());
                bidOffer.setMessage(request.getMessage());
                if (isUser) {
                    bidOffer.setUserStatus(BidStatus.PENDING);
                    bidOffer.setDriverStatus(BidStatus.PENDING);
                } else {
                    bidOffer.setDriverStatus(BidStatus.PENDING);
                    bidOffer.setUserStatus(BidStatus.PENDING);
                }
                break;
            default:
                throw new BiddingException("Invalid bid action: " + request.getAction(),
                        BiddingStatusDictionary.BID_ACTION_NOT_ALLOWED.getStatusCode());
        }

        bidOffer = bidOfferRepository.save(bidOffer);

        // Check if both parties accepted - complete session
        boolean sessionCompleted = false;
        if (bidOffer.getUserStatus() == BidStatus.ACCEPTED &&
                bidOffer.getDriverStatus() == BidStatus.ACCEPTED) {
            completeSession(bidOffer);
            sessionCompleted = true;
        }

        return BidResponse.builder()
                .bidId(bidOffer.getBidId())
                .sessionId(bidOffer.getSessionId())
                .fromParticipantId(participantId)
                .toParticipantId(isUser ? bidOffer.getDriverId() : bidOffer.getUserId())
                .amount(bidOffer.getAmount())
                .message(bidOffer.getMessage())
                .status(isUser ? bidOffer.getUserStatus().name() : bidOffer.getDriverStatus().name())
                .createdAt(convertToInstant(bidOffer.getCreatedAt()))
                .autoAcceptTriggered(false)
                .autoAcceptMessage(sessionCompleted ? "Session completed - both parties accepted" : null)
                .build();
    }

    private void completeSession(BidOffer bidOffer) throws BiddingException {
        BiddingSession session = findSessionById(bidOffer.getSessionId());
        session.setStatus(SessionStatus.COMPLETED);
        session.setSelectedDriverId(bidOffer.getDriverId());
        session.setFinalAgreedFare(bidOffer.getAmount());
        session.setSelectionMethod(SelectionMethod.MANUAL_ACCEPT);
        session.setCompletedAt(LocalDateTime.now());
        biddingSessionRepository.save(session);

        log.info("Session {} completed with driver {} at fare {}",
                session.getSessionId(), session.getSelectedDriverId(), session.getFinalAgreedFare());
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

    private Instant convertToInstant(LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant() : null;
    }
}
