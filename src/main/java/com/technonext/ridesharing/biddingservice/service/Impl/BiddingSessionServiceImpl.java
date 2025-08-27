package com.technonext.ridesharing.biddingservice.service.Impl;

import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import com.technonext.ridesharing.biddingservice.repository.*;
import com.technonext.ridesharing.biddingservice.model.entity.*;
import com.technonext.ridesharing.biddingservice.model.enums.SessionStatus;
import com.technonext.ridesharing.biddingservice.model.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.CancelBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.ExtendBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.CancelBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ExtendBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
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

    @Override
    @Transactional
    public BiddingSessionResponse createBiddingSession(BiddingSessionRequest request) {
        log.info("Creating bidding session for trip: {}", request.getTripDetails().getTripId());

        String sessionId = UUID.randomUUID().toString();

        // Create bidding config
        BiddingConfig config = BiddingConfig.builder()
                .id(UUID.randomUUID().toString())
                .sessionTimeoutMinutes(request.getBiddingConfig().getSessionTimeoutMinutes())
                .participantTimeoutSeconds(request.getBiddingConfig().getParticipantTimeoutSeconds())
                .maxCounterBids(request.getBiddingConfig().getMaxCounterBids())
                .build();
        config = biddingConfigRepository.save(config);

        // Create service details
        ServiceDetails serviceDetails = ServiceDetails.builder()
                .id(UUID.randomUUID().toString())
                .serviceType(request.getService().getServiceType())
                .serviceOption(request.getService().getServiceOption())
                .bookingType(request.getService().getBookingType())
                .serviceCategory(request.getService().getServiceCategory())
                .tripType(request.getService().getTripType())
                .scheduleType(request.getService().getScheduleType())
                .build();
        serviceDetails = serviceDetailsRepository.save(serviceDetails);

        // Create fare details
        FareDetails fareDetails = FareDetails.builder()
                .id(UUID.randomUUID().toString())
                .actualSuggestedFare(request.getFare().getActualSuggestedFare().intValue())
                .suggestedFare(request.getFare().getSuggestedFare().intValue())
                .maxFare(request.getFare().getMaxFare().intValue())
                .minFare(request.getFare().getMinFare().intValue())
                .increaseSteps(request.getFare().getIncreaseSteps())
                .decreaseSteps(request.getFare().getDecreaseSteps())
                .currency(request.getFare().getCurrency())
                .build();
        fareDetails = fareDetailsRepository.save(fareDetails);

        // Create locations
        SessionLocation pickup = createLocation(request.getPickup());
        SessionLocation destination = createLocation(request.getDestination());

        // Create user participant
        SessionParticipant userParticipant = createUserParticipant(request.getUser());

        // Create driver participants
        List<SessionParticipant> driverParticipants = request.getDrivers().stream()
                .map(this::createDriverParticipant)
                .collect(Collectors.toList());

        // Create trip details
        TripDetails tripDetails = TripDetails.builder()
                .id(UUID.randomUUID().toString())
                .tripId(request.getTripDetails().getTripId())
                .clientTripRequestId(request.getTripDetails().getClientTripRequestId())
                .tripSearchId(request.getTripDetails().getTripSearchId())
                .batchNumber(request.getTripDetails().getBatchNumber())
                .seatCapacity(request.getTripDetails().getSeatCapacity())
                .displayName(request.getTripDetails().getDisplayName())
                .description(request.getTripDetails().getDescription())
                .tags(String.join(",", request.getTripDetails().getTags()))
                .biddingConfig(config)
                .service(serviceDetails)
                .fare(fareDetails)
                .pickup(pickup)
                .destination(destination)
                .userDetails(userParticipant)
                .driverDetailsList(driverParticipants)
                .build();
        tripDetails = tripDetailsRepository.save(tripDetails);

        // Calculate session timeout
        LocalDateTime sessionTimeoutAt = LocalDateTime.now()
                .plusMinutes(config.getSessionTimeoutMinutes());

        // Create bidding session
        BiddingSession session = BiddingSession.builder()
                .sessionId(sessionId)
                .passengerId(request.getUser().getParticipantId())
                .status(SessionStatus.ACTIVE)
                .sessionTimeoutAt(sessionTimeoutAt)
                .autoAcceptEnabled(request.getUser().getUserPreference().getAutoAccept())
                .autoAcceptPrice(request.getUser().getUserPreference().getPreferredFare())
                .initialFare(request.getFare().getSuggestedFare())
                .tripDetails(tripDetails)
                .build();

        session = biddingSessionRepository.save(session);

        // Create bid offers for each driver upfront
        for (BiddingSessionRequest.Driver driver : request.getDrivers()) {
            BidOffer bidOffer = BidOffer.builder()
                    .bidId(UUID.randomUUID().toString())
                    .sessionId(sessionId)
                    .userId(request.getUser().getParticipantId())
                    .driverId(driver.getParticipantId())
                    .userStatus(BidStatus.PENDING)
                    .driverStatus(BidStatus.PENDING)
                    .build();
            bidOfferRepository.save(bidOffer);
        }

        log.info("Created bidding session {} with {} pre-allocated bid slots", sessionId, request.getDrivers().size());

        return BiddingSessionResponse.builder()
                .sessionId(session.getSessionId())
                .status(session.getStatus().name())
                .createdAt(convertToInstant(session.getCreatedAt()))
                .sessionTimeoutAt(convertToInstant(session.getSessionTimeoutAt()))
                .message("Bidding session created successfully")
                .build();
    }

    @Override
    public BiddingSessionDetailsResponse getBiddingSessionDetails(String sessionId, String participantId) throws BiddingException {
        log.info("Getting session details for session: {} by participant: {}", sessionId, participantId);

        BiddingSession session = findSessionById(sessionId);
        TripDetails tripDetails = session.getTripDetails();

        // Only passengers can view session details
        boolean isPassenger = session.getPassengerId().equals(participantId);
        if (!isPassenger) {
            throw new BiddingException("Only passengers can view session details",
                    BiddingSessionStatusDictionary.SESSION_NOT_FOUND.getStatusCode());
        }

        // Get all bids for passenger view with updated structure
        List<BiddingSessionDetailsResponse.BidDetails> allBids = getAllBidsForSession(sessionId);

        // Get all invited driver details
        List<BiddingSessionDetailsResponse.Driver> driverDetails = tripDetails.getDriverDetailsList().stream()
                .map(driver -> BiddingSessionDetailsResponse.Driver.builder()
                        .participantId(driver.getParticipantId())
                        .fullName(driver.getFullName())
                        .mobileNumber(driver.getMobileNumber())
                        .rating(driver.getRating())
                        .currentLatitude(driver.getCurrentLatitude())
                        .currentLongitude(driver.getCurrentLongitude())
                        .build())
                .collect(Collectors.toList());

        return BiddingSessionDetailsResponse.builder()
                .sessionId(session.getSessionId())
                .status(session.getStatus().name())
                .sessionTimeoutAt(convertToInstant(session.getSessionTimeoutAt()))
                .autoAcceptEnabled(session.isAutoAcceptEnabled())
                .autoAcceptPrice(session.getAutoAcceptPrice())
                .initialFare(session.getInitialFare())
                .tripDetails(BiddingSessionDetailsResponse.TripDetails.builder()
                        .tripId(tripDetails.getTripId())
                        .clientTripRequestId(tripDetails.getClientTripRequestId())
                        .tripSearchId(tripDetails.getTripSearchId())
                        .seatCapacity(tripDetails.getSeatCapacity())
                        .displayName(tripDetails.getDisplayName())
                        .description(tripDetails.getDescription())
                        .build())
                .pickup(BiddingSessionDetailsResponse.Location.builder()
                        .latitude(tripDetails.getPickup().getLatitude())
                        .longitude(tripDetails.getPickup().getLongitude())
                        .address(tripDetails.getPickup().getAddress())
                        .build())
                .destination(BiddingSessionDetailsResponse.Location.builder()
                        .latitude(tripDetails.getDestination().getLatitude())
                        .longitude(tripDetails.getDestination().getLongitude())
                        .address(tripDetails.getDestination().getAddress())
                        .build())
                .user(BiddingSessionDetailsResponse.User.builder()
                        .participantId(tripDetails.getUserDetails().getParticipantId())
                        .fullName(tripDetails.getUserDetails().getFullName())
                        .mobileNumber(tripDetails.getUserDetails().getMobileNumber())
                        .rating(tripDetails.getUserDetails().getRating())
                        .build())
                .drivers(driverDetails)
                .bids(allBids)
                .selectedDriverId(session.getSelectedDriverId())
                .finalAgreedFare(session.getFinalAgreedFare())
                .selectionMethod(session.getSelectionMethod() != null ? session.getSelectionMethod().name() : null)
                .build();
    }

    private List<BiddingSessionDetailsResponse.BidDetails> getAllBidsForSession(String sessionId) {
        List<BidOffer> allBids = bidOfferRepository.findBySessionId(sessionId);

        return allBids.stream()
                .map(bid -> {
                    String fromParticipantName = getParticipantName(sessionId, bid.getUserId());

                    return BiddingSessionDetailsResponse.BidDetails.builder()
                            .bidId(bid.getBidId())
                            .fromParticipantId(bid.getUserId())
                            .toParticipantId(bid.getDriverId())
                            .amount(bid.getAmount())
                            .message(bid.getMessage())
                            .status(bid.getDriverStatus().name())
                            .createdAt(convertToInstant(bid.getCreatedAt()))
                            .fromParticipantName(fromParticipantName)
                            .build();
                })
                .sorted(Comparator.comparing(BiddingSessionDetailsResponse.BidDetails::getCreatedAt))
                .collect(Collectors.toList());
    }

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

    @Override
    @Transactional
    public CancelBiddingSessionResponse cancelBiddingSession(String sessionId, CancelBiddingSessionRequest request) throws BiddingException {
        log.info("Cancelling session: {} with reason: {}", sessionId, request.getCancellationReason());

        BiddingSession session = findSessionById(sessionId);

        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new BiddingException("Cannot cancel session that is not active",
                    BiddingSessionStatusDictionary.SESSION_ALREADY_ENDED.getStatusCode());
        }

        session.setStatus(SessionStatus.CANCELLED);
        session.setCancellationReason(request.getCancellationReason());
        session.setCompletedAt(LocalDateTime.now());

        session = biddingSessionRepository.save(session);

        return CancelBiddingSessionResponse.builder()
                .sessionId(session.getSessionId())
                .status(session.getStatus().name())
                .cancellationReason(session.getCancellationReason())
                .cancelledAt(convertToInstant(session.getCompletedAt()))
                .message("Session cancelled successfully")
                .build();
    }

    @Override
    @Transactional
    public ExtendBiddingSessionResponse extendBiddingSession(String sessionId, ExtendBiddingSessionRequest request) throws BiddingException {
        log.info("Extending session: {} by {} minutes", sessionId, request.getAdditionalMinutes());

        BiddingSession session = findSessionById(sessionId);

        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new BiddingException("Cannot extend session that is not active",
                    BiddingSessionStatusDictionary.SESSION_ALREADY_ENDED.getStatusCode());
        }

        LocalDateTime oldTimeout = session.getSessionTimeoutAt();
        LocalDateTime newTimeout = oldTimeout.plusMinutes(request.getAdditionalMinutes());

        session.setSessionTimeoutAt(newTimeout);
        session = biddingSessionRepository.save(session);

        return ExtendBiddingSessionResponse.builder()
                .sessionId(session.getSessionId())
                .oldTimeoutAt(convertToInstant(oldTimeout))
                .newTimeoutAt(convertToInstant(newTimeout))
                .additionalMinutes(request.getAdditionalMinutes())
                .message("Session timeout extended successfully")
                .build();
    }

    @Override
    @Transactional
    public void addDriversToSession(String sessionId, List<BiddingSessionRequest.Driver> drivers) throws BiddingException {
        log.info("Adding {} drivers to session {}", drivers.size(), sessionId);

        BiddingSession session = findSessionById(sessionId);

        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new BiddingException("Cannot add drivers to inactive session",
                    BiddingSessionStatusDictionary.SESSION_ALREADY_ENDED.getStatusCode());
        }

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

        // Create driver participants for new drivers
        List<SessionParticipant> driverParticipants = newDrivers.stream()
                .map(this::createDriverParticipant)
                .toList();

        // Add new drivers to trip details
        tripDetails.getDriverDetailsList().addAll(driverParticipants);
        tripDetailsRepository.save(tripDetails);

        // Create bid offers for new drivers
        for (BiddingSessionRequest.Driver driver : newDrivers) {
            BidOffer bidOffer = BidOffer.builder()
                    .bidId(UUID.randomUUID().toString())
                    .sessionId(sessionId)
                    .userId(session.getPassengerId())
                    .driverId(driver.getParticipantId())
                    .userStatus(BidStatus.PENDING)
                    .driverStatus(BidStatus.PENDING)
                    .build();
            bidOfferRepository.save(bidOffer);
        }

        log.info("Successfully added {} new drivers to session {}", newDrivers.size(), sessionId);
    }

    private BiddingSession findSessionById(String sessionId) throws BiddingException {
        return biddingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new BiddingException("Session not found: " + sessionId,
                        BiddingSessionStatusDictionary.SESSION_NOT_FOUND.getStatusCode()));
    }

    private SessionLocation createLocation(BiddingSessionRequest.Location locationDto) {
        SessionLocation location = SessionLocation.builder()
                .id(UUID.randomUUID().toString())
                .latitude(locationDto.getLatitude())
                .longitude(locationDto.getLongitude())
                .address(locationDto.getAddress())
                .category(locationDto.getCategory())
                .source(locationDto.getSource())
                .accuracy(locationDto.getAccuracy())
                .placeId(locationDto.getPlaceId())
                .build();
        return sessionLocationRepository.save(location);
    }

    private SessionParticipant createUserParticipant(BiddingSessionRequest.User userDto) {
        SessionParticipant participant = SessionParticipant.builder()
                .id(UUID.randomUUID().toString())
                .participantId(userDto.getParticipantId())
                .role(ParticipantRole.USER)
                .fullName(userDto.getFullName())
                .mobileNumber(userDto.getMobileNumber())
                .profilePicturePath(userDto.getProfilePicturePath())
                .rating(userDto.getRating())
                .currentLatitude(userDto.getCurrentLatitude())
                .currentLongitude(userDto.getCurrentLongitude())
                .biddingEnabled(userDto.getBiddingEnabled())
                .autoAccept(userDto.getUserPreference().getAutoAccept())
                .preferredFare(userDto.getUserPreference().getPreferredFare())
                .preferredFareCurrency(userDto.getUserPreference().getPreferredFareCurrency())
                .build();
        return sessionParticipantRepository.save(participant);
    }

    private SessionParticipant createDriverParticipant(BiddingSessionRequest.Driver driverDto) {
        SessionParticipant participant = SessionParticipant.builder()
                .id(UUID.randomUUID().toString())
                .participantId(driverDto.getParticipantId())
                .role(ParticipantRole.DRIVER)
                .fullName(driverDto.getFullName())
                .mobileNumber(driverDto.getMobileNumber())
                .profilePicturePath(driverDto.getProfilePicturePath())
                .rating(driverDto.getRating())
                .currentLatitude(driverDto.getCurrentLatitude())
                .currentLongitude(driverDto.getCurrentLongitude())
                .biddingEnabled(driverDto.getBiddingEnabled())
                .build();
        return sessionParticipantRepository.save(participant);
    }

    private Instant convertToInstant(LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.atZone(ZoneId.systemDefault()).toInstant() : null;
    }
}