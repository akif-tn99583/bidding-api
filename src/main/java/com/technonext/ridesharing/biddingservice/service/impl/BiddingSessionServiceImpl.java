package com.technonext.ridesharing.biddingservice.service.impl;

import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.CancelBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.ExtendBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.CancelBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ExtendBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.SessionParticipant;
import com.technonext.ridesharing.biddingservice.model.entity.TripDetails;
import com.technonext.ridesharing.biddingservice.enums.SessionStatus;
import com.technonext.ridesharing.biddingservice.repository.BidOfferRepository;
import com.technonext.ridesharing.biddingservice.repository.BiddingConfigRepository;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import com.technonext.ridesharing.biddingservice.repository.FareDetailsRepository;
import com.technonext.ridesharing.biddingservice.repository.ServiceDetailsRepository;
import com.technonext.ridesharing.biddingservice.repository.SessionLocationRepository;
import com.technonext.ridesharing.biddingservice.repository.SessionParticipantRepository;
import com.technonext.ridesharing.biddingservice.repository.TripDetailsRepository;
import com.technonext.ridesharing.biddingservice.service.BiddingEventService;
import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import com.technonext.ridesharing.biddingservice.model.mapper.BidMapper;
import com.technonext.ridesharing.biddingservice.model.mapper.BiddingSessionMapper;
import com.technonext.ridesharing.biddingservice.service.util.DateTimeService;
import com.technonext.ridesharing.biddingservice.service.validation.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class BiddingSessionServiceImpl implements BiddingSessionService {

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
    private final BiddingEventService biddingEventService;

    @Transactional
    @Override
    public BiddingSessionResponse createBiddingSession(BiddingSessionRequest request) throws BiddingException {
        log.info("Creating bidding session for trip: {}", request.getTripDetails().getTripId());

        validationService.validateBiddingSessionRequest(request);

        String passengerId = request.getUser().getParticipantId();
        long activeSessionCount = biddingSessionRepository.countActiveSessionsByPassengerId(passengerId);

        validationService.validateUserHasNoActiveSessions(passengerId, activeSessionCount);

        String sessionId = UUID.randomUUID().toString();
        TripDetails tripDetails = buildAndSaveTripDetails(request);

        LocalDateTime sessionTimeoutAt = DateTimeService.calculateSessionTimeout(
                request.getBiddingConfig().getSessionTimeoutMinutes()
        );

        BiddingSession session = biddingSessionRepository.save(
                biddingSessionMapper.buildBiddingSession(sessionId, request, tripDetails, sessionTimeoutAt)
        );

        createInitialBidOffers(sessionId, request, session.getPassengerId());

        log.info("Created bidding session {} with {} pre-allocated bid slots",
                sessionId, request.getDrivers().size());

        publishSessionCreatedEvents(session, tripDetails);

        return biddingSessionMapper.mapToBiddingSessionResponse(session);
    }

    @Override
    public BiddingSessionDetailsResponse getBiddingSessionDetails(String sessionId, String participantId)
            throws BiddingException {
        log.info("Getting session details for session: {} by participant: {}", sessionId, participantId);

        BiddingSession session = findSessionById(sessionId);
        validationService.validatePassengerAccess(session, participantId);

        List<BiddingSessionDetailsResponse.BidDetails> allBids = getAllBidsForSession(sessionId);
        List<BiddingSessionDetailsResponse.Driver> driverDetails = biddingSessionMapper
                .mapToDriverDtoList(session.getTripDetails().getDriverDetailsList());

        return biddingSessionMapper.mapToBiddingSessionDetailsResponse(session, allBids, driverDetails);
    }

    @Transactional
    @Override
    public CancelBiddingSessionResponse cancelBiddingSession(String sessionId, CancelBiddingSessionRequest request)
            throws BiddingException {
        log.info("Cancelling session: {} with reason: {}", sessionId, request.getCancellationReason());

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "cancel");

        session.setStatus(SessionStatus.CANCELLED);
        session.setCancellationReason(request.getCancellationReason());
        session.setCompletedAt(DateTimeService.getCurrentDateTime());
        biddingSessionRepository.save(session);

        CancelBiddingSessionResponse response = biddingSessionMapper.mapToCancelResponse(
                session, "Session cancelled successfully"
        );

        publishSessionCancelledEvents(session);

        return response;
    }

    @Transactional
    @Override
    public ExtendBiddingSessionResponse extendBiddingSession(String sessionId, ExtendBiddingSessionRequest request)
            throws BiddingException {
        log.info("Extending session: {} by {} minutes", sessionId, request.getAdditionalMinutes());

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "extend");
        validationService.validateExtensionRequest(request.getAdditionalMinutes());

        LocalDateTime oldTimeout = session.getSessionTimeoutAt();
        session.setSessionTimeoutAt(DateTimeService.extendTimeout(oldTimeout, request.getAdditionalMinutes()));
        biddingSessionRepository.save(session);

        ExtendBiddingSessionResponse response = biddingSessionMapper.mapToExtendResponse(
                session, oldTimeout, request.getAdditionalMinutes(), "Session timeout extended successfully"
        );

        publishSessionExtendedEvents(session);

        return response;
    }

    @Transactional
    @Override
    public void addDriversToSession(String sessionId, List<BiddingSessionRequest.Driver> drivers)
            throws BiddingException {
        log.info("Adding {} drivers to session {}", drivers.size(), sessionId);

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "add drivers to");

        List<BiddingSessionRequest.Driver> newDrivers = filterNewDrivers(session, drivers);

        if (newDrivers.isEmpty()) {
            log.info("No new drivers to add to session {}", sessionId);
            return;
        }

        List<SessionParticipant> newDriverParticipants = saveNewDriverParticipants(session, newDrivers);

        createInitialBidOffers(
                sessionId,
                BiddingSessionRequest.builder().drivers(newDrivers).build(),
                session.getPassengerId()
        );

        publishDriversAddedEvents(session, newDriverParticipants);

        log.info("Successfully added {} new drivers to session {}", newDrivers.size(), sessionId);
    }

    @Transactional
    @Override
    public void endSession(String sessionId) throws BiddingException {
        log.info("Ending session: {}", sessionId);
        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "end");
        session.setStatus(SessionStatus.ENDED);
        session.setCompletedAt(DateTimeService.getCurrentDateTime());
        biddingSessionRepository.save(session);
    }

    @Override
    public BiddingSession findSessionById(String sessionId) throws BiddingException {
        return biddingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new BiddingException(
                        "Session not found: " + sessionId,
                        BiddingSessionStatusDictionary.SESSION_NOT_FOUND.getStatusCode()
                ));
    }

    // ========================= PRIVATE HELPER METHODS =========================

    private TripDetails buildAndSaveTripDetails(BiddingSessionRequest request) {
        TripDetails tripDetails = biddingSessionMapper.buildTripDetails(request);

        biddingConfigRepository.save(tripDetails.getBiddingConfig());
        serviceDetailsRepository.save(tripDetails.getService());
        fareDetailsRepository.save(tripDetails.getFare());
        sessionLocationRepository.save(tripDetails.getPickup());
        sessionLocationRepository.save(tripDetails.getDestination());
        sessionParticipantRepository.save(tripDetails.getUserDetails());
        sessionParticipantRepository.saveAll(tripDetails.getDriverDetailsList());

        return tripDetailsRepository.save(tripDetails);
    }

    private void createInitialBidOffers(String sessionId, BiddingSessionRequest request, String passengerId) throws BiddingException {
        BiddingSession session = findSessionById(sessionId); // load entity
        List<BidOffer> bidOffers = bidMapper.buildInitialBidOffers(session, request, passengerId);
        bidOfferRepository.saveAll(bidOffers);
    }


    private List<BiddingSessionDetailsResponse.BidDetails> getAllBidsForSession(String sessionId) {
        List<BidOffer> allBids = bidOfferRepository.findByBiddingSession_SessionId(sessionId);

        return allBids.stream()
                .map(bid -> {
                    String fromParticipantName = getParticipantName(sessionId, bid.getUserId());
                    return biddingSessionMapper.mapToBidDetailsDto(bid, fromParticipantName);
                })
                .sorted(Comparator.comparing(BiddingSessionDetailsResponse.BidDetails::getCreatedAt))
                .toList();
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

    private List<BiddingSessionRequest.Driver> filterNewDrivers(BiddingSession session,
                                                                List<BiddingSessionRequest.Driver> drivers) {
        List<String> existingDriverIds = session.getTripDetails().getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId)
                .toList();

        return drivers.stream()
                .filter(driver -> !existingDriverIds.contains(driver.getParticipantId()))
                .toList();
    }

    private List<SessionParticipant> saveNewDriverParticipants(BiddingSession session,
                                                               List<BiddingSessionRequest.Driver> newDrivers) {
        TripDetails tripDetails = session.getTripDetails();

        List<SessionParticipant> newDriverParticipants = biddingSessionMapper.buildDriverParticipants(
                BiddingSessionRequest.builder().drivers(newDrivers).build()
        );
        newDriverParticipants = sessionParticipantRepository.saveAll(newDriverParticipants);

        tripDetails.getDriverDetailsList().addAll(newDriverParticipants);
        tripDetailsRepository.save(tripDetails);

        return newDriverParticipants;
    }

    // ========================= EVENT PUBLISHING METHODS =========================

    private void publishSessionCreatedEvents(BiddingSession session, TripDetails tripDetails)
            throws BiddingException {
        BiddingSessionResponse sessionResponse = biddingSessionMapper.mapToBiddingSessionResponse(session);
        BiddingSessionDetailsResponse userDetails = getBiddingSessionDetails(
                session.getSessionId(), session.getPassengerId()
        );

        List<String> driverIds = tripDetails.getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId)
                .toList();

        List<ActiveBidsResponse> driversActiveBids = getDriversActiveBids(driverIds);

        biddingEventService.publishSessionCreatedEvents(
                session.getSessionId(),
                sessionResponse,
                session.getPassengerId(),
                userDetails,
                driverIds,
                driversActiveBids
        );
    }

    private void publishSessionCancelledEvents(BiddingSession session) throws BiddingException {
        CancelBiddingSessionResponse response = biddingSessionMapper.mapToCancelResponse(
                session, "Session cancelled successfully"
        );
        BiddingSessionDetailsResponse userDetails = getBiddingSessionDetails(
                session.getSessionId(), session.getPassengerId()
        );

        List<String> driverIds = session.getTripDetails().getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId)
                .toList();

        List<ActiveBidsResponse> driversActiveBids = getDriversActiveBids(driverIds);

        biddingEventService.publishSessionCancelledEvents(
                session.getSessionId(),
                response,
                session.getPassengerId(),
                userDetails,
                driverIds,
                driversActiveBids
        );
    }

    private void publishSessionExtendedEvents(BiddingSession session) throws BiddingException {
        ExtendBiddingSessionResponse response = biddingSessionMapper.mapToExtendResponse(
                session,
                session.getSessionTimeoutAt(),
                0,
                "Session timeout extended successfully"
        );
        BiddingSessionDetailsResponse userDetails = getBiddingSessionDetails(
                session.getSessionId(), session.getPassengerId()
        );

        List<String> driverIds = session.getTripDetails().getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId)
                .toList();

        List<ActiveBidsResponse> driversActiveBids = getDriversActiveBids(driverIds);

        biddingEventService.publishSessionExtendedEvents(
                session.getSessionId(),
                response,
                session.getPassengerId(),
                userDetails,
                driverIds,
                driversActiveBids
        );
    }

    private void publishDriversAddedEvents(BiddingSession session, List<SessionParticipant> newDriverParticipants)
            throws BiddingException {
        BiddingSessionDetailsResponse userDetails = getBiddingSessionDetails(
                session.getSessionId(), session.getPassengerId()
        );

        List<String> newDriverIds = newDriverParticipants.stream()
                .map(SessionParticipant::getParticipantId)
                .toList();

        List<ActiveBidsResponse> newDriversActiveBids = getDriversActiveBids(newDriverIds);

        biddingEventService.publishDriversAddedEvents(
                session.getSessionId(),
                newDriverIds,
                session.getPassengerId(),
                userDetails,
                newDriversActiveBids
        );
    }

    private List<ActiveBidsResponse> getDriversActiveBids(List<String> driverIds) {
        return driverIds.stream()
                .map(driverId -> {
                    List<BiddingSession> activeSessions = biddingSessionRepository
                            .findActiveSessionsByDriverId(driverId);
                    return bidMapper.buildActiveBidsResponse(activeSessions, driverId);
                })
                .toList();
    }
}