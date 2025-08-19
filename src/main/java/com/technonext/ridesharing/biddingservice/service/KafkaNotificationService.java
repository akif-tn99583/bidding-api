package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.model.dto.kafka.*;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidInitiationRequestDTO;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.DriverBid;
import com.technonext.ridesharing.biddingservice.model.entity.CounterBid;
import com.technonext.ridesharing.biddingservice.model.dto.websocket.DriverCounterBidResponseDTO;
import com.technonext.ridesharing.biddingservice.model.enums.CancellationReason;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaNotificationService {

    private final KafkaEventPublisher kafkaEventPublisher;

    // Topic names as constants
    private static final String BID_REQUEST_TO_DRIVERS_TOPIC = "bid-request-to-drivers";
    private static final String BIDDING_STARTED_FOR_RIDER_TOPIC = "bidding-started-for-rider";
    private static final String NEW_BID_RECEIVED_FOR_RIDER_TOPIC = "new-bid-received-for-rider";
    private static final String COUNTER_BID_REQUEST_TO_DRIVER_TOPIC = "counter-bid-request-to-driver";
    private static final String BID_CANCELLED_NOTIFICATION_TOPIC = "bid-cancelled-notification";
    private static final String BID_TIMEOUT_WARNING_TOPIC = "bid-timeout-warning";
    private static final String BID_COMPLETED_NOTIFICATION_TOPIC = "bid-completed-notification";
    private static final String AUTO_ACCEPT_NOTIFICATION_TOPIC = "auto-accept-notification";
    private static final String COUNTER_BID_RESPONSE_TO_RIDER_TOPIC = "counter-bid-response-to-rider";

    public void sendBidRequestToDrivers(BiddingSession session,
                                        List<BidInitiationRequestDTO.AvailableDriverDTO> drivers) {
        try {
            BidRequestToDriversMessage message = BidRequestToDriversMessage.builder()
                .biddingId(session.getBiddingId())
                .driverIds(drivers.stream()
                    .map(BidInitiationRequestDTO.AvailableDriverDTO::getDriverId)
                    .collect(Collectors.toList()))
                .tripDetails(mapTripDetailsMessage(session.getTripDetails()))
                .fareInfo(mapFareInfoMessage(session.getFareEstimate()))
                .bidConfig(BidRequestToDriversMessage.BidConfigMessage.builder()
                    .timeoutSeconds(session.getBidTimeoutSeconds())
                    .expiresAt(session.getExpiryTime())
                    .build())
                .riderInfo(BidRequestToDriversMessage.RiderInfoMessage.builder()
                    .paymentMethod("digital_wallet")
                    .build())
                .build();

            kafkaEventPublisher.publishEvent(BID_REQUEST_TO_DRIVERS_TOPIC, session.getBiddingId(), message);
            log.info("Published bid request to {} drivers for bidding: {}", drivers.size(), session.getBiddingId());

        } catch (Exception e) {
            log.error("Failed to send bid request to drivers for bidding: {}", session.getBiddingId(), e);
            throw new RuntimeException("Failed to notify drivers about bid request", e);
        }
    }

    public void sendBiddingStartedToRider(BiddingSession session) {
        try {
            BiddingStartedForRiderMessage message = BiddingStartedForRiderMessage.builder()
                .biddingId(session.getBiddingId())
                .riderId(session.getRiderId())
                .driversInvited(session.getInvitedDriverIds().size())
                .timeoutSeconds(session.getBidTimeoutSeconds())
                .expiresAt(session.getExpiryTime())
                .autoAcceptEnabled(session.isAutoAcceptEnabled())
                .autoAcceptMaxFare(session.getAutoAcceptMaxFare())
                .message("Finding drivers for your trip...")
                .build();

            kafkaEventPublisher.publishEvent(BIDDING_STARTED_FOR_RIDER_TOPIC, session.getRiderId(), message);
            log.info("Published bidding started notification to rider: {}", session.getRiderId());

        } catch (Exception e) {
            log.error("Failed to send bidding started notification to rider: {}", session.getRiderId(), e);
        }
    }

    public void sendNewBidToRider(BiddingSession session, DriverBid driverBid) {
        try {
            NewBidReceivedForRiderMessage message = NewBidReceivedForRiderMessage.builder()
                .biddingId(session.getBiddingId())
                .riderId(session.getRiderId())
                .newBid(NewBidReceivedForRiderMessage.NewBidMessage.builder()
                    .driverId(driverBid.getDriverId())
                    .proposedFare(driverBid.getProposedFare())
                    .estimatedArrivalMinutes(driverBid.getEstimatedArrivalMinutes())
                    .driverMessage(driverBid.getDriverMessage())
                    .additionalServices(driverBid.getAdditionalServices())
                    .currentLocation(driverBid.getCurrentLocation() != null ?
                        NewBidReceivedForRiderMessage.CurrentLocationMessage.builder()
                            .latitude(driverBid.getCurrentLocation().getLatitude())
                            .longitude(driverBid.getCurrentLocation().getLongitude())
                            .build() : null)
                    .build())
                .bidRank(driverBid.getBidRank() != null ? driverBid.getBidRank() : 1)
                .totalBids(1)
                .build();

            kafkaEventPublisher.publishEvent(NEW_BID_RECEIVED_FOR_RIDER_TOPIC, session.getRiderId(), message);
            log.info("Published new bid notification to rider: {} from driver: {}",
                session.getRiderId(), driverBid.getDriverId());

        } catch (Exception e) {
            log.error("Failed to send new bid notification to rider: {} for driver: {}",
                session.getRiderId(), driverBid.getDriverId(), e);
        }
    }

    public void sendCounterBidToDriver(BiddingSession session, CounterBid counterBid) {
        try {
            CounterBidRequestToDriverMessage message = CounterBidRequestToDriverMessage.builder()
                .biddingId(session.getBiddingId())
                .driverId(counterBid.getTargetDriverId())
                .riderCounterOffer(CounterBidRequestToDriverMessage.RiderCounterOfferMessage.builder()
                    .proposedFare(counterBid.getCounterFare())
                    .riderMessage(counterBid.getRiderMessage())
                    .counterBidExpiresAt(counterBid.getExpiryTime())
                    .build())
                .originalBid(CounterBidRequestToDriverMessage.OriginalBidMessage.builder()
                    .build()) // Would be populated with original bid details
                .build();

            kafkaEventPublisher.publishEvent(COUNTER_BID_REQUEST_TO_DRIVER_TOPIC, counterBid.getTargetDriverId(), message);
            log.info("Published counter bid to driver: {} for bidding: {}",
                counterBid.getTargetDriverId(), session.getBiddingId());

        } catch (Exception e) {
            log.error("Failed to send counter bid to driver: {} for bidding: {}",
                counterBid.getTargetDriverId(), session.getBiddingId(), e);
        }
    }

    public void sendCounterBidResponseToRider(BiddingSession session, CounterBid counterBid,
                                              DriverCounterBidResponseDTO response) {
        try {
            // Create a message for rider about driver's counter bid response
            // This would be a specific DTO for this purpose
            kafkaEventPublisher.publishEvent(COUNTER_BID_RESPONSE_TO_RIDER_TOPIC, session.getRiderId(), response);
            log.info("Published counter bid response to rider: {} from driver: {}",
                session.getRiderId(), response.getDriverId());

        } catch (Exception e) {
            log.error("Failed to send counter bid response to rider: {} from driver: {}",
                session.getRiderId(), response.getDriverId(), e);
        }
    }

    public void sendBidCancelledNotification(BiddingSession session, CancellationReason reason) {
        try {
            BidCancelledNotificationMessage message = BidCancelledNotificationMessage.builder()
                .biddingId(session.getBiddingId())
                .affectedDriverIds(session.getInvitedDriverIds())
                .riderId(session.getRiderId())
                .cancellationReason(reason)
                .message("Bidding has been cancelled")
                .cancelledAt(session.getCompletedAt())
                .build();

            kafkaEventPublisher.publishEvent(BID_CANCELLED_NOTIFICATION_TOPIC, session.getBiddingId(), message);
            log.info("Published bid cancelled notification for bidding: {} with reason: {}",
                session.getBiddingId(), reason);

        } catch (Exception e) {
            log.error("Failed to send bid cancelled notification for bidding: {}", session.getBiddingId(), e);
        }
    }

    public void sendBidCompletedNotification(BiddingSession session) {
        try {
            BidCompletedNotificationMessage message = BidCompletedNotificationMessage.builder()
                .biddingId(session.getBiddingId())
                .riderId(session.getRiderId())
                .notifiedDriverIds(session.getInvitedDriverIds())
                .completionReason(session.getCompletionStatus())
                .tripId("trip-" + session.getBiddingId())
                .selectedDriver(BidCompletedNotificationMessage.SelectedDriverMessage.builder()
                    .driverId(session.getSelectedDriverId())
                    .finalFare(session.getFinalAgreedFare())
                    .build())
                .completedAt(session.getCompletedAt())
                .build();

            kafkaEventPublisher.publishEvent(BID_COMPLETED_NOTIFICATION_TOPIC, session.getBiddingId(), message);
            log.info("Published bid completed notification for bidding: {} with driver: {}",
                session.getBiddingId(), session.getSelectedDriverId());

        } catch (Exception e) {
            log.error("Failed to send bid completed notification for bidding: {}", session.getBiddingId(), e);
        }
    }

    public void sendAutoAcceptNotification(BiddingSession session, DriverBid driverBid) {
        try {
            AutoAcceptNotificationMessage message = AutoAcceptNotificationMessage.builder()
                .biddingId(session.getBiddingId())
                .riderId(session.getRiderId())
                .autoAccepted(true)
                .selectedDriver(AutoAcceptNotificationMessage.SelectedDriverMessage.builder()
                    .driverId(driverBid.getDriverId())
                    .proposedFare(driverBid.getProposedFare())
                    .estimatedArrivalMinutes(driverBid.getEstimatedArrivalMinutes())
                    .reason("Fare is within your budget of " + session.getAutoAcceptMaxFare() + " BDT")
                    .build())
                .tripId("trip-" + session.getBiddingId())
                .autoAcceptedAt(session.getCompletedAt())
                .build();

            kafkaEventPublisher.publishEvent(AUTO_ACCEPT_NOTIFICATION_TOPIC, session.getRiderId(), message);
            log.info("Published auto-accept notification for bidding: {} with driver: {}",
                session.getBiddingId(), driverBid.getDriverId());

        } catch (Exception e) {
            log.error("Failed to send auto-accept notification for bidding: {}", session.getBiddingId(), e);
        }
    }

    public void sendBidTimeoutWarning(String biddingId, String recipientId, String recipientType,
                                      int secondsRemaining) {
        try {
            BidTimeoutWarningMessage message = BidTimeoutWarningMessage.builder()
                .biddingId(biddingId)
                .recipientId(recipientId)
                .recipientType(recipientType)
                .secondsRemaining(secondsRemaining)
                .message("Bidding will expire in " + secondsRemaining + " seconds")
                .build();

            kafkaEventPublisher.publishEvent(BID_TIMEOUT_WARNING_TOPIC, recipientId, message);
            log.debug("Published timeout warning for bidding: {} to {}: {} seconds remaining",
                biddingId, recipientId, secondsRemaining);

        } catch (Exception e) {
            log.error("Failed to send timeout warning for bidding: {} to {}", biddingId, recipientId, e);
        }
    }

    // Helper mapping methods
    private BidRequestToDriversMessage.TripDetailsMessage mapTripDetailsMessage(BiddingSession.TripDetails tripDetails) {
        if (tripDetails == null) return null;

        return BidRequestToDriversMessage.TripDetailsMessage.builder()
            .pickupAddress(tripDetails.getPickup() != null ? tripDetails.getPickup().getAddress() : null)
            .dropoffAddress(tripDetails.getDropOff() != null ? tripDetails.getDropOff().getAddress() : null)
            .estimatedDistanceKm(tripDetails.getEstimatedDistanceKm())
            .estimatedDurationMinutes(tripDetails.getEstimatedDurationMinutes())
            .pickupCoordinates(tripDetails.getPickup() != null ?
                BidRequestToDriversMessage.CoordinatesMessage.builder()
                    .latitude(tripDetails.getPickup().getLatitude())
                    .longitude(tripDetails.getPickup().getLongitude())
                    .build() : null)
            .dropoffCoordinates(tripDetails.getDropOff() != null ?
                BidRequestToDriversMessage.CoordinatesMessage.builder()
                    .latitude(tripDetails.getDropOff().getLatitude())
                    .longitude(tripDetails.getDropOff().getLongitude())
                    .build() : null)
            .stoppages(tripDetails.getStoppages() != null ?
                tripDetails.getStoppages().stream()
                    .map(stoppage -> BidRequestToDriversMessage.StoppageMessage.builder()
                        .address(stoppage.getAddress())
                        .latitude(stoppage.getLatitude())
                        .longitude(stoppage.getLongitude())
                        .build())
                    .collect(Collectors.toList()) : null)
            .build();
    }

    private BidRequestToDriversMessage.FareInfoMessage mapFareInfoMessage(BiddingSession.FareEstimate fareEstimate) {
        if (fareEstimate == null) return null;

        return BidRequestToDriversMessage.FareInfoMessage.builder()
            .suggestedFare(fareEstimate.getSuggestedFare())
            .minFare(fareEstimate.getMinFare())
            .maxFare(fareEstimate.getMaxFare())
            .currency(fareEstimate.getCurrency())
            .build();
    }
}