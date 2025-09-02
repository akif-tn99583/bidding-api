package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.kafka.producer.TripFinderEventPublisher;
import com.technonext.ridesharing.biddingservice.kafka.producer.WebSocketEventPublisher;
import com.technonext.ridesharing.biddingservice.model.dto.response.*;
import com.technonext.ridesharing.biddingservice.model.kafka.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BiddingEventService {

    private final TripFinderEventPublisher tripFinderEventPublisher;
    private final WebSocketEventPublisher webSocketEventPublisher;
    private final BiddingSessionService biddingSessionService;
    private final BiddingService biddingService;

    public void publishSessionCreatedEvents(String sessionId, BiddingSessionResponse response,
                                            String passengerId, List<String> driverIds) {
        try {
            // 1. Event to Trip Finder
            SessionCreatedEvent tripFinderEvent = SessionCreatedEvent.builder()
                    .sessionId(sessionId)
                    .response(response)
                    .build();
            tripFinderEventPublisher.publishSessionCreated(tripFinderEvent);

            // 2. Event to WebSocket - User Notification
            BiddingSessionDetailsResponse userDetails = biddingSessionService
                    .getBiddingSessionDetails(sessionId, passengerId);
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("SESSION_CREATED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            // 3. Events to WebSocket - Driver Notifications
            for (String driverId : driverIds) {
                List<ActiveBidsResponse> driverActiveBids = biddingService.getActiveBids(driverId);
                if (!driverActiveBids.isEmpty()) {
                    BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                            .sessionId(sessionId)
                            .recipient(driverId)
                            .eventType("NEW_SESSION_AVAILABLE")
                            .payload(driverActiveBids.getFirst())
                            .build();
                    webSocketEventPublisher.publishBidNotification(driverEvent);
                }
            }

            log.debug("Successfully published session created events for: {}", sessionId);

        } catch (Exception e) {
            log.error("Failed to publish session created events for: {}", sessionId, e);
        }
    }

    public void publishSessionCancelledEvents(String sessionId, CancelBiddingSessionResponse response,
                                              String passengerId, List<String> driverIds) {
        try {
            // 1. Event to Trip Finder
            SessionCancelledEvent tripFinderEvent = SessionCancelledEvent.builder()
                    .sessionId(sessionId)
                    .response(response)
                    .build();
            tripFinderEventPublisher.publishSessionCancelled(tripFinderEvent);

            // 2. Event to WebSocket - User Notification
            BiddingSessionDetailsResponse userDetails = biddingSessionService
                    .getBiddingSessionDetails(sessionId, passengerId);
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("SESSION_CANCELLED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            // 3. Events to WebSocket - Driver Notifications
            for (String driverId : driverIds) {
                List<ActiveBidsResponse> driverActiveBids = biddingService.getActiveBids(driverId);
                if (!driverActiveBids.isEmpty()) {
                    BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                            .sessionId(sessionId)
                            .recipient(driverId)
                            .eventType("SESSION_CANCELLED")
                            .payload(driverActiveBids.getFirst())
                            .build();
                    webSocketEventPublisher.publishBidNotification(driverEvent);
                }
            }

            log.debug("Successfully published session cancelled events for: {}", sessionId);

        } catch (Exception e) {
            log.error("Failed to publish session cancelled events for: {}", sessionId, e);
        }
    }

    public void publishSessionExtendedEvents(String sessionId, ExtendBiddingSessionResponse response,
                                             String passengerId, List<String> driverIds) {
        try {
            // 1. Event to Trip Finder
            SessionExtendedEvent tripFinderEvent = SessionExtendedEvent.builder()
                    .sessionId(sessionId)
                    .response(response)
                    .build();
            tripFinderEventPublisher.publishSessionExtended(tripFinderEvent);

            // 2. Event to WebSocket - User Notification
            BiddingSessionDetailsResponse userDetails = biddingSessionService
                    .getBiddingSessionDetails(sessionId, passengerId);
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("SESSION_EXTENDED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            // 3. Events to WebSocket - Driver Notifications
            for (String driverId : driverIds) {
                List<ActiveBidsResponse> driverActiveBids = biddingService.getActiveBids(driverId);
                if (!driverActiveBids.isEmpty()) {
                    BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                            .sessionId(sessionId)
                            .recipient(driverId)
                            .eventType("SESSION_EXTENDED")
                            .payload(driverActiveBids.getFirst())
                            .build();
                    webSocketEventPublisher.publishBidNotification(driverEvent);
                }
            }

            log.debug("Successfully published session extended events for: {}", sessionId);

        } catch (Exception e) {
            log.error("Failed to publish session extended events for: {}", sessionId, e);
        }
    }

    public void publishDriversAddedEvents(String sessionId, List<String> addedDriverIds,
                                          String passengerId, List<String> allDriverIds) {
        try {
            // 1. Event to Trip Finder
            DriversAddedEvent tripFinderEvent = DriversAddedEvent.builder()
                    .sessionId(sessionId)
                    .addedDriverIds(addedDriverIds)
                    .message("Successfully added drivers to session")
                    .build();
            tripFinderEventPublisher.publishDriversAdded(tripFinderEvent);

            // 2. Event to WebSocket - User Notification (updated session details)
            BiddingSessionDetailsResponse userDetails = biddingSessionService
                    .getBiddingSessionDetails(sessionId, passengerId);
            SessionNotificationEvent userEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("DRIVERS_ADDED")
                    .payload(userDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(userEvent);

            // 3. Events to WebSocket - Only NEW driver notifications
            for (String newDriverId : addedDriverIds) {
                List<ActiveBidsResponse> driverActiveBids = biddingService.getActiveBids(newDriverId);
                if (!driverActiveBids.isEmpty()) {
                    BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                            .sessionId(sessionId)
                            .recipient(newDriverId)
                            .eventType("NEW_SESSION_AVAILABLE")
                            .payload(driverActiveBids.getFirst())
                            .build();
                    webSocketEventPublisher.publishBidNotification(driverEvent);
                }
            }

            log.debug("Successfully published drivers added events for: {}", sessionId);

        } catch (Exception e) {
            log.error("Failed to publish drivers added events for: {}", sessionId, e);
        }
    }

    public void publishBidActionEventsForDriverInitiated(String sessionId, String bidId, String driverId,
                                                         BidResponse bidResponse, String passengerId) {
        try {
            // 1. Event to Trip Finder - Bid Activity (contains completion status)
            BidActivityEvent tripFinderEvent = BidActivityEvent.builder()
                    .sessionId(sessionId)
                    .response(bidResponse)
                    .build();
            tripFinderEventPublisher.publishBidActivity(tripFinderEvent);

            // 2. WebSocket Event - Notify PASSENGER
            BiddingSessionDetailsResponse passengerDetails = biddingSessionService
                    .getBiddingSessionDetails(sessionId, passengerId);
            SessionNotificationEvent passengerEvent = SessionNotificationEvent.builder()
                    .sessionId(sessionId)
                    .recipient(passengerId)
                    .eventType("BID_UPDATED")
                    .payload(passengerDetails)
                    .build();
            webSocketEventPublisher.publishSessionNotification(passengerEvent);

            log.debug("Successfully published driver-initiated bid action events for bid: {}", bidId);

        } catch (Exception e) {
            log.error("Failed to publish driver-initiated bid action events for bid: {}", bidId, e);
        }
    }

    public void publishBidActionEventsForPassengerInitiated(String sessionId, String bidId, String passengerId,
                                                            BidResponse bidResponse, String driverId) {
        try {
            // 1. Event to Trip Finder - Bid Activity (contains completion status)
            BidActivityEvent tripFinderEvent = BidActivityEvent.builder()
                    .sessionId(sessionId)
                    .response(bidResponse)
                    .build();
            tripFinderEventPublisher.publishBidActivity(tripFinderEvent);

            // 2. WebSocket Event - Notify DRIVER
            List<ActiveBidsResponse> driverActiveBids = biddingService.getActiveBids(driverId);
            if (!driverActiveBids.isEmpty()) {
                BidNotificationEvent driverEvent = BidNotificationEvent.builder()
                        .sessionId(sessionId)
                        .recipient(driverId)
                        .eventType("BID_UPDATED")
                        .payload(driverActiveBids.getFirst())
                        .build();
                webSocketEventPublisher.publishBidNotification(driverEvent);
            }

            log.debug("Successfully published passenger-initiated bid action events for bid: {}", bidId);

        } catch (Exception e) {
            log.error("Failed to publish passenger-initiated bid action events for bid: {}", bidId, e);
        }
    }
}