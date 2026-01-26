package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.kafka.producer.TripFinderEventPublisher;
import com.technonext.ridesharing.biddingservice.kafka.producer.WebSocketEventPublisher;
import com.technonext.ridesharing.biddingservice.model.dto.response.*;
import com.technonext.ridesharing.biddingservice.model.kafka.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Log4j2
public class BiddingEventService {

    private final TripFinderEventPublisher tripFinderEventPublisher;
    private final WebSocketEventPublisher webSocketEventPublisher;

    public void publishSessionCreatedEvents(String sessionId, BiddingSessionResponse response,
                                            String passengerId, BiddingSessionDetailsResponse userDetails,
                                            List<String> driverIds, List<ActiveBidsResponse> driversActiveBids) {
        try {
            // 1. Trip Finder Event
            SessionCreatedEvent tripFinderEvent = SessionCreatedEvent.builder()
                    .sessionId(sessionId)
                    .response(response)
                    .build();
            tripFinderEventPublisher.publishSessionCreated(tripFinderEvent);

            // 2. User WebSocket Event
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("SESSION_CREATED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            // 3. Driver WebSocket Events
            for (int i = 0; i < driverIds.size() && i < driversActiveBids.size(); i++) {
                BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                        .sessionId(sessionId)
                        .recipient(driverIds.get(i))
                        .eventType("NEW_SESSION_AVAILABLE")
                        .payload(driversActiveBids.get(i))
                        .build();
                webSocketEventPublisher.publishBidNotification(driverEvent);
            }

            log.debug("Successfully published session created events for: {}", sessionId);

        } catch (Exception e) {
            log.warn("Failed to publish session created events for: {}", sessionId, e);
        }
    }

    public void publishSessionCancelledEvents(String sessionId, CancelBiddingSessionResponse response,
                                              String passengerId, BiddingSessionDetailsResponse userDetails,
                                              List<String> driverIds, List<ActiveBidsResponse> driversActiveBids) {
        try {
            // 1. Trip Finder Event
            SessionCancelledEvent tripFinderEvent = SessionCancelledEvent.builder()
                    .sessionId(sessionId)
                    .response(response)
                    .build();
            tripFinderEventPublisher.publishSessionCancelled(tripFinderEvent);

            // 2. User WebSocket Event
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("SESSION_CANCELLED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            // 3. Driver WebSocket Events
            for (int i = 0; i < driverIds.size() && i < driversActiveBids.size(); i++) {
                BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                        .sessionId(sessionId)
                        .recipient(driverIds.get(i))
                        .eventType("SESSION_CANCELLED")
                        .payload(driversActiveBids.get(i))
                        .build();
                webSocketEventPublisher.publishBidNotification(driverEvent);
            }

            log.debug("Successfully published session cancelled events for: {}", sessionId);

        } catch (Exception e) {
            log.warn("Failed to publish session cancelled events for: {}", sessionId, e);
        }
    }

    public void publishSessionExtendedEvents(String sessionId, ExtendBiddingSessionResponse response,
                                             String passengerId, BiddingSessionDetailsResponse userDetails,
                                             List<String> driverIds, List<ActiveBidsResponse> driversActiveBids) {
        try {
            // 1. Trip Finder Event
            SessionExtendedEvent tripFinderEvent = SessionExtendedEvent.builder()
                    .sessionId(sessionId)
                    .response(response)
                    .build();
            tripFinderEventPublisher.publishSessionExtended(tripFinderEvent);

            // 2. User WebSocket Event
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("SESSION_EXTENDED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            // 3. Driver WebSocket Events
            for (int i = 0; i < driverIds.size() && i < driversActiveBids.size(); i++) {
                BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                        .sessionId(sessionId)
                        .recipient(driverIds.get(i))
                        .eventType("SESSION_EXTENDED")
                        .payload(driversActiveBids.get(i))
                        .build();
                webSocketEventPublisher.publishBidNotification(driverEvent);
            }

            log.debug("Successfully published session extended events for: {}", sessionId);

        } catch (Exception e) {
            log.warn("Failed to publish session extended events for: {}", sessionId, e);
        }
    }

    public void publishDriversAddedEvents(String sessionId, List<String> addedDriverIds,
                                          String passengerId, BiddingSessionDetailsResponse userDetails,
                                          List<ActiveBidsResponse> newDriversActiveBids) {
        try {
            // 1. Trip Finder Event
            DriversAddedEvent tripFinderEvent = DriversAddedEvent.builder()
                    .sessionId(sessionId)
                    .addedDriverIds(addedDriverIds)
                    .message("Successfully added drivers to session")
                    .build();
            tripFinderEventPublisher.publishDriversAdded(tripFinderEvent);

            // 2. User WebSocket Event
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("DRIVERS_ADDED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            // 3. New Driver WebSocket Events
            for (int i = 0; i < addedDriverIds.size() && i < newDriversActiveBids.size(); i++) {
                BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                        .sessionId(sessionId)
                        .recipient(addedDriverIds.get(i))
                        .eventType("NEW_SESSION_AVAILABLE")
                        .payload(newDriversActiveBids.get(i))
                        .build();
                webSocketEventPublisher.publishBidNotification(driverEvent);
            }

            log.debug("Successfully published drivers added events for: {}", sessionId);

        } catch (Exception e) {
            log.warn("Failed to publish drivers added events for: {}", sessionId, e);
        }
    }

    // Add this method to BiddingEventService class

    public void publishSessionCompletedEvents(String sessionId, String selectedDriverId,
                                              BigDecimal finalAgreedFare, String selectionMethod,
                                              LocalDateTime completedAt, String passengerId,
                                              BiddingSessionDetailsResponse passengerDetails,
                                              List<String> allDriverIds, String tripRequestId,
                                              List<ActiveBidsResponse> allDriversActiveBids) {
        try {
            // 1. Trip Finder Event
            SessionCompletedEvent tripFinderEvent = SessionCompletedEvent.builder()
                    .sessionId(sessionId)
                    .selectedDriverId(selectedDriverId)
                    .finalAgreedFare(finalAgreedFare)
                    .selectionMethod(selectionMethod)
                    .completedAt(completedAt)
                    .build();
            tripFinderEventPublisher.publishSessionCompleted(tripFinderEvent);

            // 2. Passenger WebSocket Event
            SessionNotificationEvent passengerEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("SESSION_COMPLETED")
                    .payload(passengerDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(passengerEvent);

            // 3. Selected Driver WebSocket Event
            ActiveBidsResponse selectedDriverActiveBids = allDriversActiveBids.stream()
                    .filter(activeBids -> activeBids.getActiveSessions().stream()
                            .anyMatch(session -> session.getSessionId().equals(sessionId)))
                    .findFirst()
                    .orElse(null);


            BidNotificationEvent selectedDriverEvent = BidNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(selectedDriverId)
                    .eventType("SESSION_WON")
                    .payload(selectedDriverActiveBids)
                    .build();
            webSocketEventPublisher.publishBidNotification(selectedDriverEvent);


            // 4. Other Drivers WebSocket Events (those who didn't get selected)

            for (int i = 0; i < allDriverIds.size() && i < allDriversActiveBids.size(); i++) {
                String driverId = allDriverIds.get(i);
                if (!driverId.equals(selectedDriverId)) {
                    BidNotificationEvent otherDriverEvent = BidNotificationEvent.builder()
                            .sessionId(sessionId)
                            .recipient(allDriverIds.get(i))
                            .eventType("SESSION_COMPLETED_OTHER_SELECTED")
                            .payload(allDriversActiveBids.get(i))
                            .build();
                    webSocketEventPublisher.publishBidNotification(otherDriverEvent);
                }
            }

            log.debug("Successfully published session completed events for: {}", sessionId);

        } catch (Exception e) {
            log.warn("Failed to publish session completed events for: {}", sessionId, e);
        }
    }

    public void publishBidActionEventsForDriverInitiated(String sessionId, String bidId, String driverId,
                                                         BigDecimal finalAgreedFare,
                                                         BidResponse bidResponse, String passengerId,
                                                         BiddingSessionDetailsResponse passengerDetails) {
        try {
            // 1. Trip Finder Event
            TripFinderNotifyEvent tripFinderNotifyEvent = TripFinderNotifyEvent.builder()
                    .participantId(driverId)
                    .participantType(ParticipantRole.DRIVER.name().toLowerCase())
                    .acceptedDriverId(null)
                    .tripRequestId(passengerDetails.getTripDetails().getClientTripRequestId())
                    .status(bidResponse.getStatus().toLowerCase())
                    .finalAgreedFare(null)
                    .build();
            tripFinderEventPublisher.publishBidActivity(tripFinderNotifyEvent);

            // 2. WebSocket Event - Notify Passenger
            SessionNotificationEvent passengerEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("BID_UPDATED")
                    .payload(passengerDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(passengerEvent);

            log.debug("Successfully published driver-initiated bid action events for bid: {}", bidId);

        } catch (Exception e) {
            log.warn("Failed to publish driver-initiated bid action events for bid: {}", bidId, e);
        }
    }

    public void publishBidActionEventsForPassengerInitiated(String sessionId, String bidId, String passengerId,
                                                            BigDecimal finalAgreedFare,
                                                            BidResponse bidResponse, String driverId,
                                                            ActiveBidsResponse driverActiveBids, String tripRequestId) {
        try {
            // 1. Trip Finder Event
            TripFinderNotifyEvent tripFinderNotifyEvent = TripFinderNotifyEvent.builder()
                    .participantId(passengerId)
                    .participantType(ParticipantRole.USER.name().toLowerCase())
                    .acceptedDriverId(bidResponse.getToParticipantId())
                    .tripRequestId(tripRequestId)
                    .status(bidResponse.getStatus().toLowerCase())
                    .finalAgreedFare(finalAgreedFare != null ? finalAgreedFare.doubleValue() : null)
                    .build();
            tripFinderEventPublisher.publishBidActivity(tripFinderNotifyEvent);

            // 2. WebSocket Event - Notify Driver
            BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(driverId)
                    .eventType("BID_UPDATED")
                    .payload(driverActiveBids)
                    .build();
            webSocketEventPublisher.publishBidNotification(driverEvent);

            log.debug("Successfully published passenger-initiated bid action events for bid: {}", bidId);

        } catch (Exception e) {
            log.warn("Failed to publish passenger-initiated bid action events for bid: {}", bidId, e);
        }
    }

    public void publishDriversRemovedEvents(String sessionId, List<String> removedDriverIds,
                                            String passengerId, BiddingSessionDetailsResponse userDetails) {
        try {
            // 1. Trip Finder Event (optional - for tracking purposes)
            DriversRemovedEvent tripFinderEvent = DriversRemovedEvent.builder()
                    .sessionId(sessionId)
                    .removedDriverIds(removedDriverIds)
                    .message("Drivers removed from session (matched elsewhere)")
                    .build();
            tripFinderEventPublisher.publishDriversRemoved(tripFinderEvent);

            // 2. User WebSocket Event - notify passenger in affected session
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("DRIVERS_REMOVED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            log.debug("Successfully published drivers removed events for session: {} (removed {} drivers)",
                    sessionId, removedDriverIds.size());

        } catch (Exception e) {
            log.warn("Failed to publish drivers removed events for session: {}", sessionId, e);
        }
    }
}