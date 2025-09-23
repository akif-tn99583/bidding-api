package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.*;
import com.technonext.ridesharing.biddingservice.model.dto.response.*;
import com.technonext.ridesharing.biddingservice.model.entity.*;
import com.technonext.ridesharing.biddingservice.model.enums.*;
import com.technonext.ridesharing.biddingservice.repository.*;
import com.technonext.ridesharing.biddingservice.service.mapper.BidMapper;
import com.technonext.ridesharing.biddingservice.service.mapper.BiddingSessionMapper;
import com.technonext.ridesharing.biddingservice.service.util.DateTimeService;
import com.technonext.ridesharing.biddingservice.service.validation.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class BiddingService {

    private final BiddingSessionRepository biddingSessionRepository;
    private final TripDetailsRepository tripDetailsRepository;
    private final BiddingConfigRepository biddingConfigRepository;
    private final ServiceDetailsRepository serviceDetailsRepository;
    private final FareDetailsRepository fareDetailsRepository;
    private final SessionLocationRepository sessionLocationRepository;
    private final SessionParticipantRepository sessionParticipantRepository;
    private final BidOfferRepository bidOfferRepository;

    private final BiddingSessionMapper biddingSessionMapper;
    private final BidMapper bidMapper;
    private final ValidationService validationService;
    private final DateTimeService dateTimeService;
    private final BiddingEventService biddingEventService;

    // ========================= BIDDING SESSION METHODS =========================

    @Transactional
    public BiddingSessionResponse createBiddingSession(BiddingSessionRequest request) throws BiddingException {
        log.info("Creating bidding session for trip: {}", request.getTripDetails().getTripId());

        validationService.validateBiddingSessionRequest(request);

        String sessionId = UUID.randomUUID().toString();
        TripDetails tripDetails = biddingSessionMapper.buildTripDetails(request);

        // Save trip and related entities
        biddingConfigRepository.save(tripDetails.getBiddingConfig());
        serviceDetailsRepository.save(tripDetails.getService());
        fareDetailsRepository.save(tripDetails.getFare());
        sessionLocationRepository.save(tripDetails.getPickup());
        sessionLocationRepository.save(tripDetails.getDestination());
        sessionParticipantRepository.save(tripDetails.getUserDetails());
        sessionParticipantRepository.saveAll(tripDetails.getDriverDetailsList());
        tripDetails = tripDetailsRepository.save(tripDetails);

        LocalDateTime sessionTimeoutAt = dateTimeService.calculateSessionTimeout(request.getBiddingConfig().getSessionTimeoutMinutes());
        BiddingSession session = biddingSessionRepository.save(
                biddingSessionMapper.buildBiddingSession(sessionId, request, tripDetails, sessionTimeoutAt)
        );

        createInitialBidOffers(sessionId, request, session.getPassengerId());

        log.info("Created bidding session {} with {} pre-allocated bid slots", sessionId, request.getDrivers().size());

        // Prepare DTOs for event publishing
        BiddingSessionResponse sessionResponse = biddingSessionMapper.mapToBiddingSessionResponse(session);
        BiddingSessionDetailsResponse userDetails = getBiddingSessionDetails(sessionId, session.getPassengerId());
        List<String> driverIds = tripDetails.getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId).toList();
        List<ActiveBidsResponse> driversActiveBids = driverIds.stream()
                .map(driverId -> getActiveBids(driverId).getFirst())
                .toList();

        // Publish session created events
        biddingEventService.publishSessionCreatedEvents(sessionId, sessionResponse,
                session.getPassengerId(), userDetails, driverIds, driversActiveBids);

        return sessionResponse;
    }

    public BiddingSessionDetailsResponse getBiddingSessionDetails(String sessionId, String participantId) throws BiddingException {
        log.info("Getting session details for session: {} by participant: {}", sessionId, participantId);

        BiddingSession session = findSessionById(sessionId);
        validationService.validatePassengerAccess(session, participantId);

        List<BiddingSessionDetailsResponse.BidDetails> allBids = getAllBidsForSession(sessionId);
        List<BiddingSessionDetailsResponse.Driver> driverDetails = biddingSessionMapper
                .mapToDriverDtoList(session.getTripDetails().getDriverDetailsList());

        return biddingSessionMapper.mapToBiddingSessionDetailsResponse(session, allBids, driverDetails);
    }

    @Transactional
    public CancelBiddingSessionResponse cancelBiddingSession(String sessionId, CancelBiddingSessionRequest request) throws BiddingException {
        log.info("Cancelling session: {} with reason: {}", sessionId, request.getCancellationReason());

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "cancel");

        session.setStatus(SessionStatus.CANCELLED);
        session.setCancellationReason(request.getCancellationReason());
        session.setCompletedAt(dateTimeService.getCurrentDateTime());
        biddingSessionRepository.save(session);

        CancelBiddingSessionResponse response = biddingSessionMapper.mapToCancelResponse(session, "Session cancelled successfully");

        BiddingSessionDetailsResponse userDetails = getBiddingSessionDetails(sessionId, session.getPassengerId());
        List<String> driverIds = session.getTripDetails().getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId).toList();
        List<ActiveBidsResponse> driversActiveBids = driverIds.stream()
                .map(driverId -> getActiveBids(driverId).getFirst())
                .toList();

        // Publish session cancelled events
        biddingEventService.publishSessionCancelledEvents(sessionId, response,
                session.getPassengerId(), userDetails, driverIds, driversActiveBids);

        return response;
    }

    @Transactional
    public ExtendBiddingSessionResponse extendBiddingSession(String sessionId, ExtendBiddingSessionRequest request) throws BiddingException {
        log.info("Extending session: {} by {} minutes", sessionId, request.getAdditionalMinutes());

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "extend");
        validationService.validateExtensionRequest(request.getAdditionalMinutes());

        LocalDateTime oldTimeout = session.getSessionTimeoutAt();
        session.setSessionTimeoutAt(dateTimeService.extendTimeout(oldTimeout, request.getAdditionalMinutes()));
        biddingSessionRepository.save(session);

        ExtendBiddingSessionResponse response = biddingSessionMapper.mapToExtendResponse(session, oldTimeout, request.getAdditionalMinutes(), "Session timeout extended successfully");

        BiddingSessionDetailsResponse userDetails = getBiddingSessionDetails(sessionId, session.getPassengerId());
        List<String> driverIds = session.getTripDetails().getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId).toList();
        List<ActiveBidsResponse> driversActiveBids = driverIds.stream()
                .map(driverId -> getActiveBids(driverId).getFirst())
                .toList();

        // Publish session extended events
        biddingEventService.publishSessionExtendedEvents(sessionId, response,
                session.getPassengerId(), userDetails, driverIds, driversActiveBids);

        return response;
    }

    @Transactional
    public void addDriversToSession(String sessionId, List<BiddingSessionRequest.Driver> drivers) throws BiddingException {
        log.info("Adding {} drivers to session {}", drivers.size(), sessionId);

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "add drivers to");

        TripDetails tripDetails = session.getTripDetails();
        List<String> existingDriverIds = tripDetails.getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId).toList();

        List<BiddingSessionRequest.Driver> newDrivers = drivers.stream()
                .filter(driver -> !existingDriverIds.contains(driver.getParticipantId()))
                .toList();

        if (newDrivers.isEmpty()) {
            log.info("No new drivers to add to session {}", sessionId);
            return;
        }

        List<SessionParticipant> newDriverParticipants = biddingSessionMapper.buildDriverParticipants(
                BiddingSessionRequest.builder().drivers(newDrivers).build()
        );
        newDriverParticipants = sessionParticipantRepository.saveAll(newDriverParticipants);

        tripDetails.getDriverDetailsList().addAll(newDriverParticipants);
        tripDetailsRepository.save(tripDetails);

        createInitialBidOffers(sessionId,
                BiddingSessionRequest.builder().drivers(newDrivers).build(),
                session.getPassengerId());

        BiddingSessionDetailsResponse userDetails = getBiddingSessionDetails(sessionId, session.getPassengerId());
        List<String> newDriverIds = newDriverParticipants.stream()
                .map(SessionParticipant::getParticipantId).toList();
        List<ActiveBidsResponse> newDriversActiveBids = newDriverIds.stream()
                .map(driverId -> getActiveBids(driverId).getFirst())
                .toList();

        // Publish drivers added events
        biddingEventService.publishDriversAddedEvents(sessionId, newDriverIds,
                session.getPassengerId(), userDetails, newDriversActiveBids);

        log.info("Successfully added {} new drivers to session {}", newDrivers.size(), sessionId);
    }

    @Transactional
    public void endSession(String sessionId) throws BiddingException {
        log.info("Ending session: {}", sessionId);
        BiddingSession session = findSessionById(sessionId);
        session.setStatus(SessionStatus.ENDED);
        session.setCompletedAt(dateTimeService.getCurrentDateTime());
        biddingSessionRepository.save(session);
    }

    // ========================= BIDDING BID METHODS =========================

    public List<ActiveBidsResponse> getActiveBids(String participantId) {
        log.info("Getting active bids for driver: {}", participantId);
        List<BiddingSession> activeSessions = biddingSessionRepository.findActiveSessionsByDriverId(participantId);
        return Collections.singletonList(bidMapper.buildActiveBidsResponse(activeSessions, participantId));
    }

    public List<ActiveBidsResponse> getActiveBidsForPassenger(String passengerId) {
        log.info("Getting active bids for passenger: {}", passengerId);
        List<BiddingSession> activeSessions = biddingSessionRepository.findActiveSessionsByDriverId(passengerId);
        return Collections.singletonList(bidMapper.buildActiveBidsResponse(activeSessions, passengerId));
    }

    @Transactional
    public BidResponse actOnBid(String bidId, String participantId, BidActionRequest request) throws BiddingException {
        log.info("Acting on bid: {} by participant: {} with action: {}", bidId, participantId, request.getAction());

        BidOffer bidOffer = findBidById(bidId);
        ParticipantRole participantRole = validationService.validateParticipantAuthorization(bidOffer, participantId, "act on");
        BiddingSession session = findSessionById(bidOffer.getSessionId());
        validationService.validateSessionIsActive(session, "act on bid");

        BidAction action = BidAction.valueOf(request.getAction().toUpperCase());
        updateBidStatus(bidOffer, participantId, action, request);
        bidOffer.setAmount(request.getCounterAmount());
        bidOffer.setMessage(request.getMessage());
        bidOffer.setUpdatedAt(dateTimeService.getCurrentDateTime());
        bidOfferRepository.save(bidOffer);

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


        BidResponse bidResponse = bidMapper.buildBidResponse(bidOffer, participantId, sessionCompleted, false);

        // ======= PUBLISH BID EVENTS =======
        String passengerId = session.getPassengerId();
        String driverId = bidOffer.getDriverId();
        String tripRequestId = session.getTripDetails().getClientTripRequestId();
        if (participantRole == ParticipantRole.DRIVER) {
            BiddingSessionDetailsResponse passengerDetails = getBiddingSessionDetails(session.getSessionId(), passengerId);
            biddingEventService.publishBidActionEventsForDriverInitiated(session.getSessionId(), bidId, participantId, bidResponse, passengerId, passengerDetails);
        } else {
            ActiveBidsResponse driverActiveBids = getActiveBids(driverId).getFirst();
            biddingEventService.publishBidActionEventsForPassengerInitiated(session.getSessionId(), bidId, participantId, bidResponse, driverId, driverActiveBids, tripRequestId);
        }

        // ======= PUBLISH SESSION COMPLETED EVENTS (if session is completed) =======
        if (sessionCompleted) {
            BiddingSessionDetailsResponse passengerDetails = getBiddingSessionDetails(session.getSessionId(), passengerId);
            List<String> allDriverIds = session.getTripDetails().getDriverDetailsList().stream()
                    .map(SessionParticipant::getParticipantId).toList();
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
            endSession(session.getSessionId());
        }

        return bidResponse;
    }

    // ========================= PRIVATE HELPERS =========================

    private void createInitialBidOffers(String sessionId, BiddingSessionRequest request, String passengerId) {
        List<BidOffer> bidOffers = bidMapper.buildInitialBidOffers(sessionId, request, passengerId);
        bidOfferRepository.saveAll(bidOffers);
    }

    private List<BiddingSessionDetailsResponse.BidDetails> getAllBidsForSession(String sessionId) {
        List<BidOffer> allBids = bidOfferRepository.findBySessionId(sessionId);

        return allBids.stream()
                .map(bid -> {
                    String fromParticipantName = getParticipantName(sessionId, bid.getUserId());
                    return biddingSessionMapper.mapToBidDetailsDto(bid, fromParticipantName);
                })
                .sorted(Comparator.comparing(BiddingSessionDetailsResponse.BidDetails::getCreatedAt))
                .collect(Collectors.toList());
    }

    private String getParticipantName(String sessionId, String participantId) {
        try {
            BiddingSession session = findSessionById(sessionId);
            TripDetails tripDetails = session.getTripDetails();

            if (tripDetails.getUserDetails().getParticipantId().equals(participantId)) {
                return tripDetails.getUserDetails().getFullName();
            }

            return tripDetails.getDriverDetailsList().stream()
                    .filter(driver -> driver.getParticipantId().equals(participantId))
                    .findFirst()
                    .map(SessionParticipant::getFullName)
                    .orElse("Unknown Participant");
        } catch (BiddingException e) {
            log.warn("Could not find participant name for ID: {}", participantId);
            return "Unknown Participant";
        }
    }

    private BiddingSession findSessionById(String sessionId) throws BiddingException {
        return biddingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new BiddingException("Session not found: " + sessionId,
                        BiddingSessionStatusDictionary.SESSION_NOT_FOUND.getStatusCode()));
    }

    private void updateBidStatus(BidOffer bidOffer, String participantId, BidAction action, BidActionRequest request) throws BiddingException {
        boolean isUser = bidOffer.getUserId().equals(participantId);

        switch (action) {
            case ACCEPT -> setBidStatus(bidOffer, isUser, BidStatus.ACCEPT);
            case REJECT -> setBidStatus(bidOffer, isUser, BidStatus.DECLINE);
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
        if (bidOffer.getUserStatus() == BidStatus.ACCEPT) {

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

    private boolean checkAutoAccept(BiddingSession session, BigDecimal driverAmount) {
        return session.isAutoAcceptEnabled() && (Objects.nonNull(driverAmount) && driverAmount.compareTo(session.getAutoAcceptPrice()) <= 0);
    }

    private BidOffer findBidById(String bidId) throws BiddingException {
        return bidOfferRepository.findById(bidId)
                .orElseThrow(() -> new BiddingException("Bid not found: " + bidId,
                        BiddingStatusDictionary.BID_NOT_FOUND.getStatusCode()));
    }
}
