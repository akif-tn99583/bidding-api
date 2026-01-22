package com.technonext.ridesharing.biddingservice.service.impl;

import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingStatusDictionary;
import com.technonext.ridesharing.biddingservice.enums.BidAction;
import com.technonext.ridesharing.biddingservice.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.internal.AffectedSessionDto;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.SessionParticipant;
import com.technonext.ridesharing.biddingservice.model.mapper.BidMapper;
import com.technonext.ridesharing.biddingservice.model.mapper.BiddingSessionMapper;
import com.technonext.ridesharing.biddingservice.repository.BidOfferRepository;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import com.technonext.ridesharing.biddingservice.service.BiddingEventService;
import com.technonext.ridesharing.biddingservice.service.BiddingService;
import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import com.technonext.ridesharing.biddingservice.service.util.DateTimeService;
import com.technonext.ridesharing.biddingservice.service.validation.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Log4j2
public class BiddingServiceImpl implements BiddingService {

    private final BiddingSessionRepository biddingSessionRepository;
    private final BidOfferRepository bidOfferRepository;

    private final BiddingSessionMapper biddingSessionMapper;
    private final BidMapper bidMapper;
    private final ValidationService validationService;
    private final BiddingEventService biddingEventService;
    private final BiddingSessionService biddingSessionService;

    @Override
    public List<ActiveBidsResponse> getActiveBids(String participantId) {
        log.info("Getting active bids for driver: {}", participantId);
        List<BiddingSession> activeSessions = biddingSessionRepository
                .findActiveSessionsByDriverId(participantId, DateTimeService.getCurrentDateTime());
        return Collections.singletonList(bidMapper.buildActiveBidsResponse(activeSessions, participantId));
    }

    @Transactional
    @Override
    public BidResponse actOnBid(String bidId, String participantId, BidActionRequest request)
            throws BiddingException {
        log.info("Acting on bid: {} by participant: {} with action: {}",
                bidId, participantId, request.getAction());

        BidOffer bidOffer = findBidById(bidId);

        // Validate bid is active
        validationService.validateBidIsActive(bidOffer);

        ParticipantRole participantRole = validationService.validateParticipantAuthorization(
                bidOffer, participantId, "act on"
        );

        // Validate bid hasn't timed out for this participant
        validationService.validateBidTimeout(bidOffer, participantRole);

        BiddingSession session = biddingSessionService.findSessionById(
                bidOffer.getBiddingSession().getSessionId()
        );

        validationService.validateSessionIsActive(session, "act on bid");

        BidAction action = BidAction.valueOf(request.getAction().toUpperCase());
        updateBidStatus(bidOffer, participantId, action, request);

        bidOfferRepository.save(bidOffer);

        boolean sessionCompleted = checkAndHandleAutoAccept(bidOffer, session, participantRole);

        BidResponse bidResponse = bidMapper.buildBidResponse(
                bidOffer, participantId, sessionCompleted, false
        );

        publishBidActionEvents(session, bidOffer, participantRole, bidResponse, sessionCompleted);

        if (sessionCompleted) {
            biddingSessionService.endSession(session.getSessionId());
        }

        return bidResponse;
    }

    // ========================= PRIVATE HELPER METHODS =========================

    private BidOffer findBidById(String bidId) throws BiddingException {
        return bidOfferRepository.findById(bidId)
                .orElseThrow(() -> new BiddingException(
                        "Bid not found: " + bidId,
                        BiddingStatusDictionary.BID_NOT_FOUND.getStatusCode()
                ));
    }

    private void updateBidStatus(BidOffer bidOffer, String participantId, BidAction action,
                                 BidActionRequest request) throws BiddingException {
        boolean isUser = bidOffer.getUserId().equals(participantId);

        switch (action) {
            case ACCEPT -> {
                setBidStatus(bidOffer, isUser, BidStatus.ACCEPT);
                refreshBidTimeouts(bidOffer);  // Refresh timeout on accept
            }
            case REJECT -> // Don't refresh - let existing timeout expire naturally
                    setBidStatus(bidOffer, isUser, BidStatus.REJECT);
            case COUNTER -> {
                handleCounterBid(bidOffer, isUser, request);
                refreshBidTimeouts(bidOffer);  // Refresh timeout on counter
            }
        }
    }

    private void setBidStatus(BidOffer bidOffer, boolean isUser, BidStatus status) {
        if (isUser) {
            bidOffer.setUserStatus(status);
        } else {
            bidOffer.setDriverStatus(status);
        }
    }

    private void refreshBidTimeouts(BidOffer bidOffer) {
        Integer timeoutSeconds = bidOffer.getBiddingSession()
                .getTripDetails()
                .getBiddingConfig()
                .getParticipantTimeoutSeconds();

        if (timeoutSeconds != null) {
            LocalDateTime newTimeout = DateTimeService.getCurrentDateTime()
                    .plusSeconds(timeoutSeconds);
            bidOffer.setDriverTimeoutAt(newTimeout);
            bidOffer.setUserTimeoutAt(newTimeout);
        }
    }

    private void handleCounterBid(BidOffer bidOffer, boolean isUser, BidActionRequest request) throws BiddingException {
        validationService.validateCounterBidRequest(request.getCounterAmount());
        bidOffer.setAmount(request.getCounterAmount());
        bidOffer.setMessage(request.getMessage());
        if (isUser) {
            bidOffer.setUserStatus(BidStatus.COUNTER);
            bidOffer.setDriverStatus(BidStatus.PENDING);
        } else {
            bidOffer.setDriverStatus(BidStatus.COUNTER);
            bidOffer.setUserStatus(BidStatus.PENDING);
        }
    }

    private boolean checkAndHandleAutoAccept(BidOffer bidOffer, BiddingSession session,
                                             ParticipantRole participantRole) throws BiddingException {
        boolean sessionCompleted = checkAndCompleteSession(bidOffer);

        if (!sessionCompleted && participantRole == ParticipantRole.DRIVER) {
            if (checkAutoAccept(session, bidOffer.getAmount())) {
                log.info("Auto-accept conditions met for session: {} by driver: {} with amount: {}",
                        session.getSessionId(), bidOffer.getDriverId(), bidOffer.getAmount());

                bidOffer.setDriverStatus(BidStatus.ACCEPT);
                bidOffer.setUserStatus(BidStatus.ACCEPT);
                bidOfferRepository.save(bidOffer);

                sessionCompleted = checkAndCompleteSession(bidOffer);
            }
        }

        return sessionCompleted;
    }

    private boolean checkAndCompleteSession(BidOffer bidOffer) throws BiddingException {
        if (bidOffer.getUserStatus() == BidStatus.ACCEPT &&
                bidOffer.getDriverStatus() == BidStatus.ACCEPT) {

            BiddingSession session = biddingSessionService.findSessionById(
                    bidOffer.getBiddingSession().getSessionId()
            );

            validationService.validateSessionIsActive(session, "complete");

            // Mark bid as completed
            bidOffer.setLifecycleStatus("COMPLETED");
            bidOfferRepository.save(bidOffer);

            biddingSessionMapper.updateSessionForCompletion(
                    session, bidOffer, DateTimeService.getCurrentDateTime()
            );
            biddingSessionRepository.save(session);

            log.info("Session {} completed with driver {} at fare {}",
                    session.getSessionId(), session.getSelectedDriverId(), session.getFinalAgreedFare());

            // Invalidate driver's bids in other sessions and notify
            List<AffectedSessionDto> affectedSessions = invalidateDriverBidsInOtherSessions(
                    bidOffer.getDriverId(),
                    session.getSessionId()
            );

            // Notify affected sessions about driver removal
            affectedSessions.forEach(affected -> biddingEventService.publishDriversRemovedEvents(
                    affected.getSessionId(),
                    List.of(bidOffer.getDriverId()),
                    affected.getPassengerId(),
                    affected.getUserDetails()
            ));

            return true;
        }
        return false;
    }

    private boolean checkAutoAccept(BiddingSession session, BigDecimal driverAmount) {
        return session.isAutoAcceptEnabled() &&
                Objects.nonNull(driverAmount) &&
                driverAmount.compareTo(session.getAutoAcceptPrice()) <= 0;
    }

    private List<AffectedSessionDto> invalidateDriverBidsInOtherSessions(String driverId, String excludeSessionId) {
        log.info("Invalidating bids for driver: {} in sessions other than: {}", driverId, excludeSessionId);

        // Find all active bids for this driver in other sessions (exclude expired)
        List<BidOffer> bidsToInvalidate = bidOfferRepository
                .findDriverActiveBidsInOtherSessions(
                        driverId,
                        excludeSessionId,
                        "ACTIVE",
                        DateTimeService.getCurrentDateTime()
                );

        if (bidsToInvalidate.isEmpty()) {
            log.info("No other active bids found for driver: {}", driverId);
            return Collections.emptyList();
        }

        // Mark all bids as invalidated
        bidsToInvalidate.forEach(bid -> bid.setLifecycleStatus("INVALIDATED"));
        bidOfferRepository.saveAll(bidsToInvalidate);

        log.info("Invalidated {} bids for driver: {}", bidsToInvalidate.size(), driverId);

        // Collect affected session information for notifications
        return bidsToInvalidate.stream()
                .map(bid -> bid.getBiddingSession().getSessionId())
                .distinct()
                .map(sessionId -> {
                    try {
                        BiddingSession session = biddingSessionService.findSessionById(sessionId);
                        String passengerId = session.getPassengerId();
                        BiddingSessionDetailsResponse userDetails = biddingSessionService
                                .getBiddingSessionDetails(sessionId, passengerId);
                        return new AffectedSessionDto(sessionId, passengerId, userDetails);
                    } catch (BiddingException e) {
                        log.error("Failed to get session details for: {}", sessionId, e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();
    }

    // ========================= EVENT PUBLISHING METHODS =========================

    private void publishBidActionEvents(BiddingSession session, BidOffer bidOffer,
                                        ParticipantRole participantRole, BidResponse bidResponse,
                                        boolean sessionCompleted) throws BiddingException {
        String passengerId = session.getPassengerId();
        String driverId = bidOffer.getDriverId();
        String tripRequestId = session.getTripDetails().getClientTripRequestId();

        if (participantRole == ParticipantRole.DRIVER) {
            BiddingSessionDetailsResponse passengerDetails = biddingSessionService
                    .getBiddingSessionDetails(session.getSessionId(), passengerId);

            biddingEventService.publishBidActionEventsForDriverInitiated(
                    session.getSessionId(),
                    bidOffer.getBidId(),
                    bidOffer.getDriverId(),
                    session.getFinalAgreedFare(),
                    bidResponse,
                    passengerId,
                    passengerDetails
            );
        } else {
            ActiveBidsResponse driverActiveBids = getActiveBids(driverId).getFirst();

            biddingEventService.publishBidActionEventsForPassengerInitiated(
                    session.getSessionId(),
                    bidOffer.getBidId(),
                    passengerId,
                    session.getFinalAgreedFare(),
                    bidResponse,
                    driverId,
                    driverActiveBids,
                    tripRequestId
            );
        }

        if (sessionCompleted) {
            publishSessionCompletedEvents(session, tripRequestId, passengerId);
        }
    }

    private void publishSessionCompletedEvents(BiddingSession session, String tripRequestId,
                                               String passengerId) throws BiddingException {
        BiddingSessionDetailsResponse passengerDetails = biddingSessionService
                .getBiddingSessionDetails(session.getSessionId(), passengerId);

        List<String> allDriverIds = session.getTripDetails().getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId)
                .toList();

        List<ActiveBidsResponse> allDriversActiveBids = allDriverIds.stream()
                .map(dId -> getActiveBids(dId).getFirst())
                .toList();

        biddingEventService.publishSessionCompletedEvents(
                session.getSessionId(),
                session.getSelectedDriverId(),
                session.getFinalAgreedFare(),
                session.getSelectionMethod().name(),
                session.getCompletedAt(),
                passengerId,
                passengerDetails,
                allDriverIds,
                tripRequestId,
                allDriversActiveBids
        );
    }
}