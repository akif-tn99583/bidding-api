package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.CancelBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.ExtendBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.CancelBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ExtendBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.SessionParticipant;
import com.technonext.ridesharing.biddingservice.model.entity.TripDetails;
import com.technonext.ridesharing.biddingservice.model.enums.SessionStatus;
import com.technonext.ridesharing.biddingservice.repository.*;
import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import com.technonext.ridesharing.biddingservice.service.mapper.BidMapper;
import com.technonext.ridesharing.biddingservice.service.mapper.BiddingSessionMapper;
import com.technonext.ridesharing.biddingservice.service.util.DateTimeService;
import com.technonext.ridesharing.biddingservice.service.validation.ValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BiddingSessionServiceImpl implements BiddingSessionService {

    private final BiddingSessionRepository biddingSessionRepository;
    private final TripDetailsRepository tripDetailsRepository;
    private final BiddingConfigRepository biddingConfigRepository;
    private final ServiceDetailsRepository serviceDetailsRepository;
    private final FareDetailsRepository fareDetailsRepository;
    private final SessionLocationRepository sessionLocationRepository;
    private final SessionParticipantRepository sessionParticipantRepository;
    private final BidOfferRepository bidOfferRepository;

    // Clean mappers and services
    private final BiddingSessionMapper biddingSessionMapper;
    private final BidMapper bidMapper;
    private final ValidationService validationService;
    private final DateTimeService dateTimeService;

    @Override
    @Transactional
    public BiddingSessionResponse createBiddingSession(BiddingSessionRequest request) throws BiddingException {
        log.info("Creating bidding session for trip: {}", request.getTripDetails().getTripId());

        validationService.validateBiddingSessionRequest(request);

        String sessionId = UUID.randomUUID().toString();

        TripDetails tripDetails = biddingSessionMapper.buildTripDetails(request);

        biddingConfigRepository.save(tripDetails.getBiddingConfig());
        serviceDetailsRepository.save(tripDetails.getService());
        fareDetailsRepository.save(tripDetails.getFare());
        sessionLocationRepository.save(tripDetails.getPickup());
        sessionLocationRepository.save(tripDetails.getDestination());
        sessionParticipantRepository.save(tripDetails.getUserDetails());
        sessionParticipantRepository.saveAll(tripDetails.getDriverDetailsList());
        tripDetails = tripDetailsRepository.save(tripDetails);

        LocalDateTime sessionTimeoutAt = dateTimeService.calculateSessionTimeout(request.getBiddingConfig().getSessionTimeoutMinutes());
        BiddingSession session = biddingSessionRepository.save(biddingSessionMapper.buildBiddingSession(sessionId, request, tripDetails, sessionTimeoutAt));

        createInitialBidOffers(sessionId, request, session.getPassengerId());

        log.info("Created bidding session {} with {} pre-allocated bid slots", sessionId, request.getDrivers().size());

        return biddingSessionMapper.mapToBiddingSessionResponse(session);
    }

    @Override
    public BiddingSessionDetailsResponse getBiddingSessionDetails(String sessionId, String participantId) throws BiddingException {
        log.info("Getting session details for session: {} by participant: {}", sessionId, participantId);

        BiddingSession session = findSessionById(sessionId);

        // Validate passenger access
        validationService.validatePassengerAccess(session, participantId);

        // Get all bids for passenger view
        List<BiddingSessionDetailsResponse.BidDetails> allBids = getAllBidsForSession(sessionId);

        // Get all invited driver details
        List<BiddingSessionDetailsResponse.Driver> driverDetails = biddingSessionMapper
                .mapToDriverDtoList(session.getTripDetails().getDriverDetailsList());

        return biddingSessionMapper.mapToBiddingSessionDetailsResponse(session, allBids, driverDetails);
    }

    @Override
    @Transactional
    public CancelBiddingSessionResponse cancelBiddingSession(String sessionId, CancelBiddingSessionRequest request) throws BiddingException {
        log.info("Cancelling session: {} with reason: {}", sessionId, request.getCancellationReason());

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "cancel");

        session.setStatus(SessionStatus.CANCELLED);
        session.setCancellationReason(request.getCancellationReason());
        session.setCompletedAt(dateTimeService.getCurrentDateTime());

        biddingSessionRepository.save(session);

        return biddingSessionMapper.mapToCancelResponse(session, "Session cancelled successfully");
    }

    @Override
    @Transactional
    public ExtendBiddingSessionResponse extendBiddingSession(String sessionId, ExtendBiddingSessionRequest request) throws BiddingException {
        log.info("Extending session: {} by {} minutes", sessionId, request.getAdditionalMinutes());

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "extend");
        validationService.validateExtensionRequest(request.getAdditionalMinutes());

        LocalDateTime oldTimeout = session.getSessionTimeoutAt();
        session.setSessionTimeoutAt(dateTimeService.extendTimeout(oldTimeout, request.getAdditionalMinutes()));

        biddingSessionRepository.save(session);

        return biddingSessionMapper.mapToExtendResponse(session, oldTimeout, request.getAdditionalMinutes(), "Session timeout extended successfully");
    }

    @Override
    @Transactional
    public void addDriversToSession(String sessionId, List<BiddingSessionRequest.Driver> drivers) throws BiddingException {
        log.info("Adding {} drivers to session {}", drivers.size(), sessionId);

        BiddingSession session = findSessionById(sessionId);
        validationService.validateSessionIsActive(session, "add drivers to");

        TripDetails tripDetails = session.getTripDetails();
        List<String> existingDriverIds = tripDetails.getDriverDetailsList().stream()
                .map(SessionParticipant::getParticipantId)
                .toList();

        // Filter out existing drivers
        List<BiddingSessionRequest.Driver> newDrivers = drivers.stream()
                .filter(driver -> !existingDriverIds.contains(driver.getParticipantId()))
                .toList();

        if (newDrivers.isEmpty()) {
            log.info("No new drivers to add to session {}", sessionId);
            return;
        }

        // Create and save new driver participants
        List<SessionParticipant> newDriverParticipants = biddingSessionMapper.buildDriverParticipants(
                BiddingSessionRequest.builder().drivers(newDrivers).build()
        );
        newDriverParticipants = sessionParticipantRepository.saveAll(newDriverParticipants);

        // Add new drivers to trip details
        tripDetails.getDriverDetailsList().addAll(newDriverParticipants);
        tripDetailsRepository.save(tripDetails);

        // Create bid offers for new drivers
        createInitialBidOffers(sessionId,
                BiddingSessionRequest.builder().drivers(newDrivers).build(),
                session.getPassengerId());

        log.info("Successfully added {} new drivers to session {}", newDrivers.size(), sessionId);
    }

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

    //Todo: need to figure out a better way to do this
    private String getParticipantName(String sessionId, String participantId) {
        try {
            BiddingSession session = findSessionById(sessionId);
            TripDetails tripDetails = session.getTripDetails();

            // Check if it's the user
            if (tripDetails.getUserDetails().getParticipantId().equals(participantId)) {
                return tripDetails.getUserDetails().getFullName();
            }

            // Check if it's one of the drivers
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
}