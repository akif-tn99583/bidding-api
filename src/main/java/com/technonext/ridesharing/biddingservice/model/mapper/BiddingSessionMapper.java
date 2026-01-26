package com.technonext.ridesharing.biddingservice.model.mapper;

import com.technonext.ridesharing.biddingservice.model.dto.response.CancelBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ExtendBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.entity.*;
import com.technonext.ridesharing.biddingservice.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.enums.SelectionMethod;
import com.technonext.ridesharing.biddingservice.enums.SessionStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class BiddingSessionMapper {

    public BiddingConfig buildBiddingConfig(BiddingSessionRequest request) {
        return BiddingConfig.builder()
                .id(UUID.randomUUID().toString())
                .sessionTimeoutMinutes(request.getBiddingConfig().getSessionTimeoutMinutes())
                .participantTimeoutSeconds(request.getBiddingConfig().getParticipantTimeoutSeconds())
                .maxCounterBids(request.getBiddingConfig().getMaxCounterBids())
                .build();
    }

    public ServiceDetails buildServiceDetails(BiddingSessionRequest request) {
        return ServiceDetails.builder()
                .id(UUID.randomUUID().toString())
                .serviceType(request.getService().getServiceType())
                .serviceOption(request.getService().getServiceOption())
                .bookingType(request.getService().getBookingType())
                .serviceCategory(request.getService().getServiceCategory())
                .tripType(request.getService().getTripType())
                .scheduleType(request.getService().getScheduleType())
                .build();
    }

    public FareDetails buildFareDetails(BiddingSessionRequest request) {
        return FareDetails.builder()
                .id(UUID.randomUUID().toString())
                .actualSuggestedFare(request.getFare().getActualSuggestedFare().intValue())
                .suggestedFare(request.getFare().getSuggestedFare().intValue())
                .maxFare(request.getFare().getMaxFare().intValue())
                .minFare(request.getFare().getMinFare().intValue())
                .increaseSteps(request.getFare().getIncreaseSteps())
                .decreaseSteps(request.getFare().getDecreaseSteps())
                .currency(request.getFare().getCurrency())
                .build();
    }

    public SessionLocation buildPickupLocation(BiddingSessionRequest request) {
        return buildLocation(request.getPickup());
    }

    public SessionLocation buildDestinationLocation(BiddingSessionRequest request) {
        return buildLocation(request.getDestination());
    }

    public SessionParticipant buildUserParticipant(BiddingSessionRequest request) {
        BiddingSessionRequest.User userDto = request.getUser();
        return SessionParticipant.builder()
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
    }

    public List<SessionParticipant> buildDriverParticipants(BiddingSessionRequest request) {
        return request.getDrivers().stream()
                .map(driverDto -> SessionParticipant.builder()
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
                        .serviceType(driverDto.getAssignedVehicle().getServiceType())
                        .serviceOption(driverDto.getAssignedVehicle().getServiceOption())
                        .name(driverDto.getAssignedVehicle().getName())
                        .model(driverDto.getAssignedVehicle().getModel())
                        .brand(driverDto.getAssignedVehicle().getBrand())
                        .year(driverDto.getAssignedVehicle().getYear())
                        .color(driverDto.getAssignedVehicle().getColor())
                        .numberPlate(driverDto.getAssignedVehicle().getNumberPlate())
                        .totalRide(driverDto.getTotalRide())
                        .build())
                .collect(Collectors.toList());
    }

    public List<SessionLocation> buildStoppages(BiddingSessionRequest request) {
        return request.getStoppages() != null ? request.getStoppages().stream()
                .map(this::buildLocation)
                .collect(Collectors.toList()) : null;
    }

    public TripDetails buildTripDetails(BiddingSessionRequest request) {
        BiddingConfig biddingConfig = buildBiddingConfig(request);
        ServiceDetails serviceDetails = buildServiceDetails(request);
        FareDetails fareDetails = buildFareDetails(request);
        SessionLocation pickup = buildPickupLocation(request);
        SessionLocation destination = buildDestinationLocation(request);
        SessionParticipant userParticipant = buildUserParticipant(request);
        List<SessionParticipant> driverParticipants = buildDriverParticipants(request);
        List<SessionLocation> stoppages = buildStoppages(request);

        return TripDetails.builder()
                .id(UUID.randomUUID().toString())
                .tripId(request.getTripDetails().getTripId())
                .clientTripRequestId(request.getTripDetails().getClientTripRequestId())
                .tripSearchId(request.getTripDetails().getTripSearchId())
                .batchNumber(request.getTripDetails().getBatchNumber())
                .seatCapacity(request.getTripDetails().getSeatCapacity())
                .displayName(request.getTripDetails().getDisplayName())
                .description(request.getTripDetails().getDescription())
                .tags(String.join(",", request.getTripDetails().getTags()))
                .biddingConfig(biddingConfig)
                .service(serviceDetails)
                .fare(fareDetails)
                .pickup(pickup)
                .destination(destination)
                .userDetails(userParticipant)
                .driverDetailsList(driverParticipants)
                .stoppages(stoppages)
                .build();
    }

    public BiddingSession buildBiddingSession(String sessionId,
                                              BiddingSessionRequest request,
                                              TripDetails tripDetails,
                                              LocalDateTime sessionTimeoutAt) {
        return BiddingSession.builder()
                .sessionId(sessionId)
                .passengerId(request.getUser().getParticipantId())
                .status(SessionStatus.ACTIVE)
                .sessionTimeoutAt(sessionTimeoutAt)
                .autoAcceptEnabled(request.getUser().getUserPreference().getAutoAccept())
                .autoAcceptPrice(request.getUser().getUserPreference().getPreferredFare())
                .initialFare(request.getFare().getSuggestedFare())
                .tripDetails(tripDetails)
                .build();
    }

    // In BiddingSessionMapper
    public void updateSessionForCompletion(BiddingSession session, BidOffer bidOffer, LocalDateTime completedAt) {
        session.setStatus(SessionStatus.COMPLETED);
        session.setSelectedDriverId(bidOffer.getDriverId());
        session.setFinalAgreedFare(bidOffer.getAmount());
        session.setSelectionMethod(SelectionMethod.MANUAL_ACCEPT);
        session.setCompletedAt(completedAt);
    }

    // Response mapping methods
    public BiddingSessionResponse mapToBiddingSessionResponse(BiddingSession session) {
        return BiddingSessionResponse.builder()
                .sessionId(session.getSessionId())
                .status(session.getStatus().name())
                .createdAt(session.getCreatedAt())
                .sessionTimeoutAt(convertToInstant(session.getSessionTimeoutAt()))
                .duration(session.getTripDetails().getBiddingConfig() != null
                        ? session.getTripDetails().getBiddingConfig().getParticipantTimeoutSeconds() : null)
                .message("Bidding session created successfully")
                .build();
    }

    public BiddingSessionDetailsResponse mapToBiddingSessionDetailsResponse(BiddingSession session,
                                                                            List<BiddingSessionDetailsResponse.BidDetails> allBids,
                                                                            List<BiddingSessionDetailsResponse.Driver> driverDetails) {
        TripDetails tripDetails = session.getTripDetails();

        return BiddingSessionDetailsResponse.builder()
                .sessionId(session.getSessionId())
                .status(session.getStatus().name())
                .sessionTimeoutAt(convertToInstant(session.getSessionTimeoutAt()))
                .createdAt(session.getCreatedAt())
                .duration(session.getTripDetails().getBiddingConfig() != null
                        ? session.getTripDetails().getBiddingConfig().getParticipantTimeoutSeconds() : null)
                .autoAcceptEnabled(session.isAutoAcceptEnabled())
                .autoAcceptPrice(session.getAutoAcceptPrice())
                .initialFare(session.getInitialFare())
                .maxFare(session.getTripDetails().getFare().getMaxFare() != null ?
                        BigDecimal.valueOf(session.getTripDetails().getFare().getMaxFare()) : null)
                .minFare(session.getTripDetails().getFare().getMinFare() != null ?
                        BigDecimal.valueOf(session.getTripDetails().getFare().getMinFare()) : null)
                .increaseSteps(session.getTripDetails().getFare().getIncreaseSteps())
                .decreaseSteps(session.getTripDetails().getFare().getDecreaseSteps())
                .currency(session.getTripDetails().getFare().getCurrency())
                .tripDetails(mapToTripDetailsDto(tripDetails))
                .pickup(mapToLocationDto(tripDetails.getPickup()))
                .destination(mapToLocationDto(tripDetails.getDestination()))
                .stoppages(mapToStoppages(tripDetails.getStoppages()))
                .user(mapToUserDto(tripDetails.getUserDetails()))
                .drivers(driverDetails)
                .bids(allBids)
                .selectedDriverId(session.getSelectedDriverId())
                .finalAgreedFare(session.getFinalAgreedFare())
                .selectionMethod(session.getSelectionMethod() != null ? session.getSelectionMethod().name() : null)
                .build();
    }

    private List<BiddingSessionDetailsResponse.Location> mapToStoppages(List<SessionLocation> stoppages) {
        return stoppages.stream()
                .map(this::mapToLocationDto)
                .collect(Collectors.toList());
    }

    public BiddingSessionDetailsResponse.TripDetails mapToTripDetailsDto(TripDetails tripDetails) {
        return BiddingSessionDetailsResponse.TripDetails.builder()
                .tripId(tripDetails.getTripId())
                .clientTripRequestId(tripDetails.getClientTripRequestId())
                .tripSearchId(tripDetails.getTripSearchId())
                .seatCapacity(tripDetails.getSeatCapacity())
                .displayName(tripDetails.getDisplayName())
                .description(tripDetails.getDescription())
                .build();
    }

    public BiddingSessionDetailsResponse.Location mapToLocationDto(SessionLocation location) {
        return BiddingSessionDetailsResponse.Location.builder()
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .address(location.getAddress())
                .stoppageOrder(location.getStoppageOrder())
                .build();
    }

    public BiddingSessionDetailsResponse.User mapToUserDto(SessionParticipant userDetails) {
        return BiddingSessionDetailsResponse.User.builder()
                .participantId(userDetails.getParticipantId())
                .fullName(userDetails.getFullName())
                .mobileNumber(userDetails.getMobileNumber())
                .rating(userDetails.getRating())
                .build();
    }

    public List<BiddingSessionDetailsResponse.Driver> mapToDriverDtoList(List<SessionParticipant> driverDetailsList) {
        return driverDetailsList.stream()
                .map(driver -> BiddingSessionDetailsResponse.Driver.builder()
                        .participantId(driver.getParticipantId())
                        .fullName(driver.getFullName())
                        .mobileNumber(driver.getMobileNumber())
                        .rating(driver.getRating())
                        .profilePicturePath(driver.getProfilePicturePath())
                        .currentLatitude(driver.getCurrentLatitude())
                        .currentLongitude(driver.getCurrentLongitude())
                        .totalRide(driver.getTotalRide())
                        .assignedVehicle(mapToDriverAssignedVehicle(driver))
                        .build())
                .collect(Collectors.toList());
    }

    private BiddingSessionDetailsResponse.Vehicle mapToDriverAssignedVehicle(SessionParticipant driver) {
        return BiddingSessionDetailsResponse.Vehicle.builder()
                .serviceType(driver.getServiceType())
                .serviceOption(driver.getServiceOption())
                .name(driver.getName())
                .model(driver.getModel())
                .brand(driver.getBrand())
                .year(driver.getYear())
                .color(driver.getColor())
                .numberPlate(driver.getNumberPlate())
                .build();
    }

    public BiddingSessionDetailsResponse.BidDetails mapToBidDetailsDto(BidOffer bid, String fromParticipantName) {
        return BiddingSessionDetailsResponse.BidDetails.builder()
                .bidId(bid.getBidId())
                .fromParticipantId(bid.getUserId())
                .toParticipantId(bid.getDriverId())
                .amount(bid.getAmount())
                .message(bid.getMessage())
                .status(bid.getDriverStatus().name())
                .fromParticipantName(fromParticipantName)
                .bidTimeoutAt(convertToInstant(bid.getUserTimeoutAt()))
                .createdAt(bid.getCreatedAt())
                .distanceToPickUp(bid.getPickUpToDropOffDistance())
                .timeToPickUp(bid.getTimeToPickUp())
                .pickUpToDropOffDistance(bid.getPickUpToDropOffDistance())
                .pickUpToDropOffTime(bid.getPickUpToDropOffTime())
                .build();
    }

    private SessionLocation buildLocation(BiddingSessionRequest.Location locationDto) {
        return SessionLocation.builder()
                .id(UUID.randomUUID().toString())
                .latitude(locationDto.getLatitude())
                .longitude(locationDto.getLongitude())
                .address(locationDto.getAddress())
                .category(locationDto.getCategory())
                .source(locationDto.getSource())
                .accuracy(locationDto.getAccuracy())
                .placeId(locationDto.getPlaceId())
                .stoppageOrder(locationDto.getStoppageOrder())
                .build();
    }

    public CancelBiddingSessionResponse mapToCancelResponse(BiddingSession session, String message) {
        return CancelBiddingSessionResponse.builder()
                .sessionId(session.getSessionId())
                .status(session.getStatus().name())
                .cancellationReason(session.getCancellationReason())
                .cancelledAt(convertToInstant(session.getCompletedAt()))
                .message(message)
                .build();
    }

    public ExtendBiddingSessionResponse mapToExtendResponse(BiddingSession session,
                                                            LocalDateTime oldTimeout,
                                                            int additionalMinutes,
                                                            String message) {
        return ExtendBiddingSessionResponse.builder()
                .sessionId(session.getSessionId())
                .oldTimeoutAt(convertToInstant(oldTimeout))
                .newTimeoutAt(convertToInstant(session.getSessionTimeoutAt()))
                .additionalMinutes(additionalMinutes)
                .message(message)
                .build();
    }

    private Instant convertToInstant(LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.atZone(ZoneId.systemDefault()).toInstant() : null;
    }
}