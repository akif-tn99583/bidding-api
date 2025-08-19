package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.model.dto.request.BidInitiationRequestDTO;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidInitiationResponseDTO;
import com.technonext.ridesharing.biddingservice.model.dto.websocket.*;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.DriverBid;
import com.technonext.ridesharing.biddingservice.model.enums.*;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import com.technonext.ridesharing.biddingservice.repository.DriverBidRepository;
import com.technonext.ridesharing.biddingservice.repository.CounterBidRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BiddingService {

    private final BiddingSessionRepository biddingSessionRepository;
    private final DriverBidRepository driverBidRepository;
    private final CounterBidRepository counterBidRepository;
    private final KafkaNotificationService kafkaNotificationService;
    private final BidEventService bidEventService;
    private final AutoAcceptService autoAcceptService;
    private final TripFinderNotificationService tripFinderNotificationService;

    @Transactional
    public BidInitiationResponseDTO initiateBidding(BidInitiationRequestDTO request) {
        log.info("Initiating bidding for trip search: {}", request.getTripSearchId());

        validateNoDuplicateBidding(request.getTripSearchId());

        BiddingSession session = createBiddingSession(request);
        BiddingSession savedSession = biddingSessionRepository.save(session);

        bidEventService.logBidInitiated(savedSession.getBiddingId(), request.getRiderId(),
            request.getAvailableDrivers().size());

        kafkaNotificationService.sendBidRequestToDrivers(savedSession, request.getAvailableDrivers());
        kafkaNotificationService.sendBiddingStartedToRider(savedSession);

        savedSession.setStatus(BidStatus.DRIVERS_NOTIFIED);
        biddingSessionRepository.save(savedSession);

        return buildBidInitiationResponse(savedSession, request);
    }

    @Transactional
    public void handleDriverBidSubmission(DriverBidSubmissionDTO bidSubmission) {
        log.info("Processing driver bid submission for bidding: {}", bidSubmission.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(bidSubmission.getBiddingId());
        if (sessionOpt.isEmpty() || !isSessionActive(sessionOpt.get())) {
            log.warn("Bidding session not found or not active: {}", bidSubmission.getBiddingId());
            return;
        }

        BiddingSession session = sessionOpt.get();

        if (driverBidRepository.existsByBiddingIdAndDriverIdAndIsWithdrawnFalse(
            bidSubmission.getBiddingId(), bidSubmission.getDriverId())) {
            log.warn("Driver {} already submitted bid for bidding {}",
                bidSubmission.getDriverId(), bidSubmission.getBiddingId());
            return;
        }

        DriverBid driverBid = createDriverBid(bidSubmission);
        driverBidRepository.save(driverBid);

        session.setStatus(BidStatus.BIDS_RECEIVED);
        biddingSessionRepository.save(session);

        bidEventService.logDriverBidSubmitted(session.getBiddingId(), bidSubmission.getDriverId(),
            bidSubmission.getDriverBid().getProposedFare());

        if (session.isAutoAcceptEnabled()) {
            boolean autoAccepted = autoAcceptService.checkAndProcessAutoAccept(session, driverBid);
            if (autoAccepted) {
                return;
            }
        }

        kafkaNotificationService.sendNewBidToRider(session, driverBid);
    }

    @Transactional
    public void handleRiderCounterBid(RiderCounterBidDTO counterBid) {
        log.info("Processing rider counter bid for bidding: {}", counterBid.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(counterBid.getBiddingId());
        if (sessionOpt.isEmpty() || !isSessionActive(sessionOpt.get())) {
            log.warn("Bidding session not found or not active: {}", counterBid.getBiddingId());
            return;
        }

        BiddingSession session = sessionOpt.get();

        long existingCounterBids = counterBidRepository.countByBiddingIdAndRiderId(
            counterBid.getBiddingId(), counterBid.getRiderId());

        if (existingCounterBids >= session.getMaxCounterBids()) {
            log.warn("Counter bid limit exceeded for rider: {}", counterBid.getRiderId());
            return;
        }

        com.technonext.ridesharing.biddingservice.model.entity.CounterBid entityCounterBid =
            createCounterBid(counterBid);
        counterBidRepository.save(entityCounterBid);

        session.setStatus(BidStatus.COUNTER_BIDDING);
        biddingSessionRepository.save(session);

        bidEventService.logCounterBidSent(session.getBiddingId(), counterBid.getRiderId(),
            counterBid.getCounterBidDetails().getCounterFare());

        kafkaNotificationService.sendCounterBidToDriver(session, entityCounterBid);
    }

    @Transactional
    public void handleDriverCounterBidResponse(DriverCounterBidResponseDTO response) {
        log.info("Processing driver counter bid response for bidding: {}", response.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(response.getBiddingId());
        if (sessionOpt.isEmpty()) {
            return;
        }

        BiddingSession session = sessionOpt.get();

        Optional<com.technonext.ridesharing.biddingservice.model.entity.CounterBid> counterBidOpt =
            counterBidRepository.findTopByBiddingIdAndTargetDriverIdOrderBySentAtDesc(
                response.getBiddingId(), response.getDriverId());

        if (counterBidOpt.isEmpty()) {
            log.warn("Counter bid not found for driver: {}", response.getDriverId());
            return;
        }

        com.technonext.ridesharing.biddingservice.model.entity.CounterBid counterBid = counterBidOpt.get();

        counterBid.setResponseType(response.getCounterBidResponse().getResponseType());
        counterBid.setFinalFare(response.getCounterBidResponse().getFinalFare());
        counterBid.setDriverMessage(response.getCounterBidResponse().getDriverMessage());
        counterBid.setRespondedAt(response.getResponseTime());
        counterBidRepository.save(counterBid);

        bidEventService.logCounterBidResponse(session.getBiddingId(), response.getDriverId(),
            response.getCounterBidResponse().getResponseType());

        if (response.getCounterBidResponse().getResponseType() == BidResponseType.ACCEPTED) {
            completeBiddingWithDriver(session, response.getDriverId(),
                response.getCounterBidResponse().getFinalFare(),
                SelectionMethod.COUNTER_BID_ACCEPTED);
        } else {
            kafkaNotificationService.sendCounterBidResponseToRider(session, counterBid, response);
        }
    }

    @Transactional
    public void handleRiderDriverSelection(RiderBidSelectionDTO selection) {
        log.info("Processing rider driver selection for bidding: {}", selection.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(selection.getBiddingId());
        if (sessionOpt.isEmpty() || !isSessionActive(sessionOpt.get())) {
            log.warn("Cannot select driver - session not found or not active: {}", selection.getBiddingId());
            return;
        }

        BiddingSession session = sessionOpt.get();

        Optional<DriverBid> driverBidOpt = driverBidRepository.findByBiddingIdAndDriverId(
            selection.getBiddingId(), selection.getSelectedDriverId());

        if (driverBidOpt.isEmpty()) {
            log.warn("No bid found for selected driver: {}", selection.getSelectedDriverId());
            return;
        }

        completeBiddingWithDriver(session, selection.getSelectedDriverId(),
            selection.getFinalAgreedFare(), SelectionMethod.RIDER_MANUAL);
    }

    @Transactional
    public void handleBiddingCancellation(BidCancellationDTO cancellation) {
        log.info("Processing bidding cancellation: {}", cancellation.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(cancellation.getBiddingId());
        if (sessionOpt.isEmpty()) {
            return;
        }

        BiddingSession session = sessionOpt.get();

        session.setStatus(BidStatus.CANCELLED);
        session.setCancellationReason(cancellation.getCancellationReason().name());
        session.setCompletedAt(LocalDateTime.now());
        biddingSessionRepository.save(session);

        bidEventService.logBiddingCancelled(session.getBiddingId(), cancellation.getCancelledBy(),
            cancellation.getCancellationReason());

        kafkaNotificationService.sendBidCancelledNotification(session, cancellation.getCancellationReason());
    }

    @Transactional
    public void handleDriverLocationUpdate(DriverLocationUpdateDTO locationUpdate) {
        log.info("Processing driver location update for bidding: {}", locationUpdate.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(locationUpdate.getBiddingId());
        if (sessionOpt.isEmpty() || !isSessionActive(sessionOpt.get())) {
            log.warn("Bidding session not found or not active: {}", locationUpdate.getBiddingId());
            return;
        }

        Optional<DriverBid> driverBidOpt = driverBidRepository.findByBiddingIdAndDriverId(
            locationUpdate.getBiddingId(), locationUpdate.getDriverId());

        if (driverBidOpt.isPresent()) {
            DriverBid driverBid = driverBidOpt.get();

            if (driverBid.getCurrentLocation() != null) {
                driverBid.getCurrentLocation().setLatitude(locationUpdate.getLatitude());
                driverBid.getCurrentLocation().setLongitude(locationUpdate.getLongitude());
                driverBid.getCurrentLocation().setUpdatedAt(locationUpdate.getUpdatedAt());
            } else {
                driverBid.setCurrentLocation(DriverBid.DriverLocation.builder()
                    .latitude(locationUpdate.getLatitude())
                    .longitude(locationUpdate.getLongitude())
                    .updatedAt(locationUpdate.getUpdatedAt())
                    .build());
            }

            if (locationUpdate.getUpdatedEta() != null) {
                driverBid.setEstimatedArrivalMinutes(locationUpdate.getUpdatedEta());
            }

            driverBidRepository.save(driverBid);

            bidEventService.logDriverLocationUpdate(locationUpdate.getBiddingId(),
                locationUpdate.getDriverId(), locationUpdate.getUpdatedEta());

            log.info("Updated location for driver {} in bidding {}",
                locationUpdate.getDriverId(), locationUpdate.getBiddingId());
        }
    }

    @Transactional
    public void handleRiderAutoAcceptDisabled(RiderAutoAcceptDisabledDTO autoAcceptDisabled) {
        log.info("Processing rider auto-accept disabled for bidding: {}", autoAcceptDisabled.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(autoAcceptDisabled.getBiddingId());
        if (sessionOpt.isEmpty()) {
            log.warn("Bidding session not found: {}", autoAcceptDisabled.getBiddingId());
            return;
        }

        BiddingSession session = sessionOpt.get();

        if (session.isAutoAcceptEnabled()) {
            session.setAutoAcceptEnabled(false);
            biddingSessionRepository.save(session);

            bidEventService.logAutoAcceptDisabled(session.getBiddingId(),
                autoAcceptDisabled.getRiderId(), autoAcceptDisabled.getReason());

            log.info("Auto-accept disabled for bidding: {} by rider: {}",
                session.getBiddingId(), autoAcceptDisabled.getRiderId());
        }
    }

    private void completeBiddingWithDriver(BiddingSession session, String driverId,
                                           BigDecimal finalFare, SelectionMethod selectionMethod) {
        session.setSelectedDriverId(driverId);
        session.setFinalAgreedFare(finalFare);
        session.setSelectionMethod(selectionMethod);
        session.setStatus(BidStatus.DRIVER_SELECTED);
        session.setCompletionStatus(BidCompletionStatus.DRIVER_SELECTED);
        session.setCompletedAt(LocalDateTime.now());
        session.setTripHandoverToken("handover-token-" + UUID.randomUUID().toString());

        biddingSessionRepository.save(session);

        bidEventService.logDriverSelected(session.getBiddingId(), driverId, finalFare, selectionMethod);

        kafkaNotificationService.sendBidCompletedNotification(session);

        tripFinderNotificationService.notifyDriverSelected(session);
    }

    private BiddingSession createBiddingSession(BidInitiationRequestDTO request) {
        return BiddingSession.builder()
            .biddingId("bidding-" + UUID.randomUUID().toString())
            .tripSearchId(request.getTripSearchId())
            .riderId(request.getRiderId())
            .status(BidStatus.INITIATED)
            .createdAt(LocalDateTime.now())
            .expiryTime(LocalDateTime.now().plusSeconds(
                request.getBidConfiguration().getBidTimeoutSeconds()))
            .autoAcceptEnabled(request.getAutoAcceptanceConfig().isAutoAcceptEnabled())
            .autoAcceptMaxFare(request.getAutoAcceptanceConfig().getAutoAcceptMaxFare())
            .bidTimeoutSeconds(request.getBidConfiguration().getBidTimeoutSeconds())
            .maxCounterBids(request.getBidConfiguration().getMaxCounterBids())
            .invitedDriverIds(request.getAvailableDrivers().stream()
                .map(BidInitiationRequestDTO.AvailableDriverDTO::getDriverId)
                .collect(Collectors.toList()))
            .tripDetails(mapTripDetails(request.getTripDetails()))
            .fareEstimate(mapFareEstimate(request.getFareEstimate()))
            .promoDetails(mapPromoDetails(request.getPromoDetails()))
            .build();
    }

    private DriverBid createDriverBid(DriverBidSubmissionDTO submission) {
        return DriverBid.builder()
            .biddingId(submission.getBiddingId())
            .driverId(submission.getDriverId())
            .proposedFare(submission.getDriverBid().getProposedFare())
            .estimatedArrivalMinutes(submission.getDriverBid().getEstimatedArrivalMinutes())
            .driverMessage(submission.getDriverBid().getDriverMessage())
            .additionalServices(submission.getDriverBid().getAdditionalServices())
            .vehicleAmenities(submission.getDriverBid().getVehicleAmenities())
            .currentLocation(submission.getDriverLocation() != null ?
                DriverBid.DriverLocation.builder()
                    .latitude(submission.getDriverLocation().getLatitude())
                    .longitude(submission.getDriverLocation().getLongitude())
                    .updatedAt(submission.getDriverLocation().getUpdatedAt())
                    .build() : null)
            .submittedAt(submission.getBidSubmissionTime())
            .isWithdrawn(false)
            .build();
    }

    private com.technonext.ridesharing.biddingservice.model.entity.CounterBid createCounterBid(RiderCounterBidDTO counterBid) {
        return com.technonext.ridesharing.biddingservice.model.entity.CounterBid.builder()
            .biddingId(counterBid.getBiddingId())
            .riderId(counterBid.getRiderId())
            .targetDriverId(counterBid.getCounterBidDetails().getTargetDriverId())
            .counterBidType(counterBid.getCounterBidType())
            .counterFare(counterBid.getCounterBidDetails().getCounterFare())
            .riderMessage(counterBid.getCounterBidDetails().getRiderMessage())
            .additionalRequests(counterBid.getCounterBidDetails().getAdditionalRequests())
            .maxWaitTimeMinutes(counterBid.getCounterBidDetails().getMaxWaitTimeMinutes())
            .sentAt(LocalDateTime.now())
            .expiryTime(LocalDateTime.now().plusSeconds(counterBid.getCounterBidExpirySeconds()))
            .build();
    }

    private boolean isSessionActive(BiddingSession session) {
        return List.of(BidStatus.INITIATED, BidStatus.DRIVERS_NOTIFIED,
                BidStatus.BIDS_RECEIVED, BidStatus.COUNTER_BIDDING)
            .contains(session.getStatus()) &&
            LocalDateTime.now().isBefore(session.getExpiryTime());
    }

    private void validateNoDuplicateBidding(String tripSearchId) {
        Long count = biddingSessionRepository.countByTripSearchIdAndStatusIn(tripSearchId,
            List.of(BidStatus.INITIATED, BidStatus.DRIVERS_NOTIFIED,
                BidStatus.BIDS_RECEIVED, BidStatus.COUNTER_BIDDING));

        if (count != null && count > 0) {
            throw new IllegalStateException("Active bidding session already exists for trip: " + tripSearchId);
        }
    }

    private BidInitiationResponseDTO buildBidInitiationResponse(BiddingSession session,
                                                                BidInitiationRequestDTO request) {
        return BidInitiationResponseDTO.builder()
            .biddingId(session.getBiddingId())
            .bidInitiationId(request.getBidInitiationId())
            .tripSearchId(session.getTripSearchId())
            .status(session.getStatus())
            .riderId(session.getRiderId())
            .selectedDrivers(request.getAvailableDrivers().stream()
                .map(driver -> BidInitiationResponseDTO.SelectedDriverDTO.builder()
                    .driverId(driver.getDriverId())
                    .invitationStatus("SENT")
                    .invitationSentAt(LocalDateTime.now())
                    .build())
                .collect(Collectors.toList()))
            .bidExpiryTime(session.getExpiryTime())
            .webSocketChannels(BidInitiationResponseDTO.WebSocketChannelsDTO.builder()
                .riderChannel("rider-channel-" + session.getRiderId())
                .driverChannels(request.getAvailableDrivers().stream()
                    .map(driver -> BidInitiationResponseDTO.DriverChannelDTO.builder()
                        .driverId(driver.getDriverId())
                        .channel("driver-channel-" + driver.getDriverId())
                        .build())
                    .collect(Collectors.toList()))
                .build())
            .autoAcceptanceResult(BidInitiationResponseDTO.AutoAcceptanceResultDTO.builder()
                .wasAutoAccepted(false)
                .reason(AutoAcceptReason.NO_QUALIFYING_BIDS_YET)
                .build())
            .message("Bid initiated successfully. Waiting for driver responses.")
            .createdAt(session.getCreatedAt())
            .build();
    }

    // Helper mapping methods
    private BiddingSession.TripDetails mapTripDetails(BidInitiationRequestDTO.TripDetailsDTO dto) {
        return BiddingSession.TripDetails.builder()
            .pickup(mapLocationInfo(dto.getPickup()))
            .dropOff(mapLocationInfo(dto.getDropOff()))
            .stoppages(dto.getStoppages() != null ?
                dto.getStoppages().stream()
                    .map(this::mapLocationInfo)
                    .collect(Collectors.toList()) : null)
            .estimatedDistanceKm(dto.getEstimatedDistanceKm())
            .estimatedDurationMinutes(dto.getEstimatedDurationMinutes())
            .pickupEtaMinutes(dto.getPickupEtaMinutes())
            .build();
    }

    private BiddingSession.LocationInfo mapLocationInfo(BidInitiationRequestDTO.LocationDTO dto) {
        return BiddingSession.LocationInfo.builder()
            .latitude(dto.getLatitude())
            .longitude(dto.getLongitude())
            .address(dto.getAddress())
            .zoneInfo(dto.getZoneInfo() != null ?
                BiddingSession.ZoneInfo.builder()
                    .zoneId(dto.getZoneInfo().getZoneId())
                    .zoneName(dto.getZoneInfo().getZoneName())
                    .zoneCode(dto.getZoneInfo().getZoneCode())
                    .zoneCategory(dto.getZoneInfo().getZoneCategory().name())
                    .zoneTags(dto.getZoneInfo().getZoneTags().stream()
                        .map(Enum::name)
                        .collect(Collectors.toList()))
                    .build() : null)
            .build();
    }

    private BiddingSession.FareEstimate mapFareEstimate(BidInitiationRequestDTO.FareEstimateDTO dto) {
        return BiddingSession.FareEstimate.builder()
            .suggestedFare(dto.getSuggestedFare())
            .minFare(dto.getMinFare())
            .maxFare(dto.getMaxFare())
            .currency(dto.getCurrency())
            .surgeMultiplier(dto.getSurgeMultiplier())
            .fareDetails(dto.getFareDetails() != null ?
                BiddingSession.FareDetails.builder()
                    .baseFare(dto.getFareDetails().getBaseFare())
                    .distanceFare(dto.getFareDetails().getDistanceFare())
                    .timeFare(dto.getFareDetails().getTimeFare())
                    .safetyCoverageFee(dto.getFareDetails().getSafetyCoverageFee())
                    .fareCalculationType(dto.getFareDetails().getFareCalculationType())
                    .build() : null)
            .build();
    }

    private BiddingSession.PromoDetails mapPromoDetails(BidInitiationRequestDTO.PromoDetailsDTO dto) {
        if (dto == null) return null;

        return BiddingSession.PromoDetails.builder()
            .hasPromo(dto.isHasPromo())
            .promoCode(dto.getPromoCode())
            .discountType(dto.getDiscountType().name())
            .discountValue(dto.getDiscountValue())
            .maxDiscountCap(dto.getMaxDiscountCap())
            .finalFareAfterPromo(dto.getFinalFareAfterPromo())
            .build();
    }


    @Transactional
    public void handleDriverBidWithdrawal(DriverBidWithdrawalDTO withdrawal) {
        log.info("Processing driver bid withdrawal for bidding: {}", withdrawal.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(withdrawal.getBiddingId());
        if (sessionOpt.isEmpty() || !isSessionActive(sessionOpt.get())) {
            log.warn("Bidding session not found or not active: {}", withdrawal.getBiddingId());
            return;
        }

        Optional<DriverBid> driverBidOpt = driverBidRepository.findByBiddingIdAndDriverId(
            withdrawal.getBiddingId(), withdrawal.getDriverId());

        if (driverBidOpt.isPresent()) {
            DriverBid driverBid = driverBidOpt.get();

            if (!driverBid.isWithdrawn()) {
                driverBid.setWithdrawn(true);
                driverBid.setWithdrawalReason(withdrawal.getWithdrawalReason());
                driverBid.setUpdatedAt(withdrawal.getWithdrawnAt());

                driverBidRepository.save(driverBid);

                bidEventService.logDriverBidWithdrawal(withdrawal.getBiddingId(),
                    withdrawal.getDriverId(), withdrawal.getWithdrawalReason());

                // Check if this was the last available bid
                long activeBidsCount = driverBidRepository.countByBiddingIdAndIsWithdrawnFalse(withdrawal.getBiddingId());

                if (activeBidsCount == 0) {
                    BiddingSession session = sessionOpt.get();
                    session.setStatus(BidStatus.EXPIRED);
                    session.setCompletionStatus(BidCompletionStatus.NO_BIDS_RECEIVED);
                    session.setCompletedAt(LocalDateTime.now());
                    biddingSessionRepository.save(session);

                    kafkaNotificationService.sendBidCancelledNotification(session,
                        CancellationReason.NO_DRIVERS_AVAILABLE);
                }

                log.info("Driver {} withdrew bid from bidding {}",
                    withdrawal.getDriverId(), withdrawal.getBiddingId());
            }
        }
    }

    @Transactional
    public void handleRiderBidTimeoutExtension(RiderBidTimeoutExtensionDTO timeoutExtension) {
        log.info("Processing rider bid timeout extension for bidding: {}", timeoutExtension.getBiddingId());

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(timeoutExtension.getBiddingId());
        if (sessionOpt.isEmpty()) {
            log.warn("Bidding session not found: {}", timeoutExtension.getBiddingId());
            return;
        }

        BiddingSession session = sessionOpt.get();

        // Check if session is still active and can be extended
        if (isSessionActive(session)) {
            LocalDateTime currentExpiry = session.getExpiryTime();
            LocalDateTime newExpiry = currentExpiry.plusSeconds(timeoutExtension.getAdditionalSeconds());

            // Limit maximum extension (e.g., max 2 minutes additional)
            LocalDateTime maxAllowedExpiry = LocalDateTime.now().plusMinutes(2);
            if (newExpiry.isAfter(maxAllowedExpiry)) {
                newExpiry = maxAllowedExpiry;
            }

            session.setExpiryTime(newExpiry);
            biddingSessionRepository.save(session);

            bidEventService.logBidTimeoutExtension(timeoutExtension.getBiddingId(),
                timeoutExtension.getRiderId(), timeoutExtension.getAdditionalSeconds(),
                timeoutExtension.getReason());

            log.info("Extended bidding timeout for {} by {} seconds",
                timeoutExtension.getBiddingId(), timeoutExtension.getAdditionalSeconds());
        } else {
            log.warn("Cannot extend timeout for inactive bidding session: {}", timeoutExtension.getBiddingId());
        }
    }
}