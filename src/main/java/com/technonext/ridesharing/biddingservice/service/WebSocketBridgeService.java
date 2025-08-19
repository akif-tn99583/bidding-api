package com.technonext.ridesharing.biddingservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.ridesharing.biddingservice.model.dto.kafka.*;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.DriverBid;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service responsible for bridging bidding events to WebSocket Gateway
 * This converts bidding service events into WebSocket messages
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketBridgeService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    // Topic names
    private static final String WEBSOCKET_RIDER_TOPIC = "websocket-rider-message";
    private static final String WEBSOCKET_DRIVER_TOPIC = "websocket-driver-message";
    private static final String WEBSOCKET_BROADCAST_TOPIC = "websocket-broadcast-message";

    /**
     * Notifies riders about bidding start via WebSocket
     */
    public void notifyBiddingStarted(BiddingSession session) {
        try {
            Map<String, Object> payload = Map.of(
                "type", "BIDDING_STARTED",
                "biddingId", session.getBiddingId(),
                "riderId", session.getRiderId(),
                "driversInvited", session.getInvitedDriverIds().size(),
                "timeoutSeconds", session.getBidTimeoutSeconds(),
                "expiresAt", session.getExpiryTime().toString(),
                "autoAcceptEnabled", session.isAutoAcceptEnabled(),
                "autoAcceptMaxFare", session.getAutoAcceptMaxFare(),
                "message", "Finding drivers for your trip...",
                "timestamp", LocalDateTime.now().toString()
            );

            WebSocketMessage message = createWebSocketMessage(
                "BIDDING_STARTED",
                session.getRiderId(),
                "RIDER",
                payload
            );

            sendToWebSocketGateway(WEBSOCKET_RIDER_TOPIC, message);
            log.info("Sent bidding started notification to WebSocket for rider: {}", session.getRiderId());

        } catch (Exception e) {
            log.error("Failed to notify bidding started via WebSocket for rider: {}", session.getRiderId(), e);
        }
    }

    /**
     * Notifies drivers about new bid requests via WebSocket
     */
    public void notifyDriversAboutBidRequest(BiddingSession session, List<String> driverIds) {
        try {
            for (String driverId : driverIds) {
                Map<String, Object> payload = Map.of(
                    "type", "BID_REQUEST",
                    "biddingId", session.getBiddingId(),
                    "driverId", driverId,
                    "tripDetails", createTripDetailsMap(session),
                    "fareInfo", createFareInfoMap(session),
                    "bidConfig", Map.of(
                        "timeoutSeconds", session.getBidTimeoutSeconds(),
                        "expiresAt", session.getExpiryTime().toString()
                    ),
                    "timestamp", LocalDateTime.now().toString()
                );

                WebSocketMessage message = createWebSocketMessage(
                    "BID_REQUEST",
                    driverId,
                    "DRIVER",
                    payload
                );

                sendToWebSocketGateway(WEBSOCKET_DRIVER_TOPIC, message);
            }

            log.info("Sent bid request notifications to {} drivers via WebSocket", driverIds.size());

        } catch (Exception e) {
            log.error("Failed to notify drivers about bid request via WebSocket", e);
        }
    }

    /**
     * Notifies rider about new bid received via WebSocket
     */
    public void notifyRiderAboutNewBid(BiddingSession session, DriverBid driverBid) {
        try {
            Map<String, Object> payload = Map.of(
                "type", "NEW_BID_RECEIVED",
                "biddingId", session.getBiddingId(),
                "riderId", session.getRiderId(),
                "newBid", createDriverBidMap(driverBid),
                "bidRank", driverBid.getBidRank() != null ? driverBid.getBidRank() : 1,
                "totalBids", 1, // This should be calculated from actual bids count
                "timestamp", LocalDateTime.now().toString()
            );

            WebSocketMessage message = createWebSocketMessage(
                "NEW_BID_RECEIVED",
                session.getRiderId(),
                "RIDER",
                payload
            );

            sendToWebSocketGateway(WEBSOCKET_RIDER_TOPIC, message);
            log.info("Sent new bid notification to WebSocket for rider: {} from driver: {}",
                session.getRiderId(), driverBid.getDriverId());

        } catch (Exception e) {
            log.error("Failed to notify rider about new bid via WebSocket", e);
        }
    }

    /**
     * Sends timeout warning to users via WebSocket
     */
    public void sendTimeoutWarning(String biddingId, String recipientId, String recipientType, int secondsRemaining) {
        try {
            Map<String, Object> payload = Map.of(
                "type", "BID_TIMEOUT_WARNING",
                "biddingId", biddingId,
                "recipientId", recipientId,
                "recipientType", recipientType,
                "secondsRemaining", secondsRemaining,
                "message", "Bidding will expire in " + secondsRemaining + " seconds",
                "timestamp", LocalDateTime.now().toString()
            );

            WebSocketMessage message = createWebSocketMessage(
                "BID_TIMEOUT_WARNING",
                recipientId,
                recipientType,
                payload
            );

            String topic = "RIDER".equals(recipientType) ? WEBSOCKET_RIDER_TOPIC : WEBSOCKET_DRIVER_TOPIC;
            sendToWebSocketGateway(topic, message);

            log.info("Sent timeout warning to WebSocket for {} {}: {} seconds remaining",
                recipientType, recipientId, secondsRemaining);

        } catch (Exception e) {
            log.error("Failed to send timeout warning via WebSocket", e);
        }
    }

    /**
     * Notifies about bid completion via WebSocket
     */
    public void notifyBidCompleted(BiddingSession session, List<String> notifiedDriverIds) {
        try {
            // Notify rider
            Map<String, Object> riderPayload = Map.of(
                "type", "BID_COMPLETED",
                "biddingId", session.getBiddingId(),
                "completionStatus", session.getCompletionStatus().name(),
                "selectedDriverId", session.getSelectedDriverId() != null ? session.getSelectedDriverId() : "",
                "finalFare", session.getFinalAgreedFare() != null ? session.getFinalAgreedFare() : 0,
                "tripHandoverToken", session.getTripHandoverToken() != null ? session.getTripHandoverToken() : "",
                "completedAt", session.getCompletedAt() != null ? session.getCompletedAt().toString() : "",
                "timestamp", LocalDateTime.now().toString()
            );

            WebSocketMessage riderMessage = createWebSocketMessage(
                "BID_COMPLETED",
                session.getRiderId(),
                "RIDER",
                riderPayload
            );
            sendToWebSocketGateway(WEBSOCKET_RIDER_TOPIC, riderMessage);

            // Notify all invited drivers
            for (String driverId : notifiedDriverIds) {
                Map<String, Object> driverPayload = Map.of(
                    "type", "BID_COMPLETED",
                    "biddingId", session.getBiddingId(),
                    "driverId", driverId,
                    "wasSelected", driverId.equals(session.getSelectedDriverId()),
                    "completionStatus", session.getCompletionStatus().name(),
                    "timestamp", LocalDateTime.now().toString()
                );

                WebSocketMessage driverMessage = createWebSocketMessage(
                    "BID_COMPLETED",
                    driverId,
                    "DRIVER",
                    driverPayload
                );
                sendToWebSocketGateway(WEBSOCKET_DRIVER_TOPIC, driverMessage);
            }

            log.info("Sent bid completed notifications via WebSocket for bidding: {}", session.getBiddingId());

        } catch (Exception e) {
            log.error("Failed to notify bid completion via WebSocket", e);
        }
    }

    /**
     * Notifies about auto-accept via WebSocket
     */
    public void notifyAutoAccept(BiddingSession session, DriverBid driverBid) {
        try {
            Map<String, Object> payload = Map.of(
                "type", "AUTO_ACCEPT_NOTIFICATION",
                "biddingId", session.getBiddingId(),
                "riderId", session.getRiderId(),
                "autoAccepted", true,
                "selectedDriver", Map.of(
                    "driverId", driverBid.getDriverId(),
                    "proposedFare", driverBid.getProposedFare(),
                    "estimatedArrivalMinutes", driverBid.getEstimatedArrivalMinutes() != null ? driverBid.getEstimatedArrivalMinutes() : 0,
                    "reason", "Fare is within your budget of " + session.getAutoAcceptMaxFare() + " BDT"
                ),
                "tripHandoverToken", session.getTripHandoverToken(),
                "autoAcceptedAt", session.getCompletedAt().toString(),
                "timestamp", LocalDateTime.now().toString()
            );

            WebSocketMessage message = createWebSocketMessage(
                "AUTO_ACCEPT_NOTIFICATION",
                session.getRiderId(),
                "RIDER",
                payload
            );

            sendToWebSocketGateway(WEBSOCKET_RIDER_TOPIC, message);
            log.info("Sent auto-accept notification via WebSocket for bidding: {} with driver: {}",
                session.getBiddingId(), driverBid.getDriverId());

        } catch (Exception e) {
            log.error("Failed to notify auto-accept via WebSocket", e);
        }
    }

    /**
     * Notifies about bid cancellation via WebSocket
     */
    public void notifyBidCancelled(BiddingSession session, String reason) {
        try {
            Map<String, Object> payload = Map.of(
                "type", "BID_CANCELLED",
                "biddingId", session.getBiddingId(),
                "cancellationReason", reason,
                "message", "Bidding has been cancelled",
                "cancelledAt", session.getCompletedAt() != null ? session.getCompletedAt().toString() : LocalDateTime.now().toString(),
                "timestamp", LocalDateTime.now().toString()
            );

            // Notify rider
            WebSocketMessage riderMessage = createWebSocketMessage(
                "BID_CANCELLED",
                session.getRiderId(),
                "RIDER",
                payload
            );
            sendToWebSocketGateway(WEBSOCKET_RIDER_TOPIC, riderMessage);

            // Notify all invited drivers
            for (String driverId : session.getInvitedDriverIds()) {
                WebSocketMessage driverMessage = createWebSocketMessage(
                    "BID_CANCELLED",
                    driverId,
                    "DRIVER",
                    payload
                );
                sendToWebSocketGateway(WEBSOCKET_DRIVER_TOPIC, driverMessage);
            }

            log.info("Sent bid cancelled notifications via WebSocket for bidding: {}", session.getBiddingId());

        } catch (Exception e) {
            log.error("Failed to notify bid cancellation via WebSocket", e);
        }
    }

    private WebSocketMessage createWebSocketMessage(String type, String targetUserId, String targetUserType, Map<String, Object> payload) {
        return WebSocketMessage.builder()
            .type(type)
            .targetUserId(targetUserId)
            .targetUserType(targetUserType)
            .payload(payload)
            .timestamp(LocalDateTime.now())
            .sourceService("bidding-service")
            .build();
    }

    private void sendToWebSocketGateway(String topic, WebSocketMessage message) {
        try {
            kafkaTemplate.send(topic, message.getTargetUserId(), message);
        } catch (Exception e) {
            log.error("Failed to send message to WebSocket Gateway via Kafka topic: {}", topic, e);
        }
    }

    private Map<String, Object> createTripDetailsMap(BiddingSession session) {
        if (session.getTripDetails() == null) return Map.of();

        Map<String, Object> tripDetails = new HashMap<>();
        BiddingSession.TripDetails details = session.getTripDetails();

        if (details.getPickup() != null) {
            tripDetails.put("pickupAddress", details.getPickup().getAddress());
            tripDetails.put("pickupCoordinates", Map.of(
                "latitude", details.getPickup().getLatitude(),
                "longitude", details.getPickup().getLongitude()
            ));
        }

        if (details.getDropOff() != null) {
            tripDetails.put("dropoffAddress", details.getDropOff().getAddress());
            tripDetails.put("dropoffCoordinates", Map.of(
                "latitude", details.getDropOff().getLatitude(),
                "longitude", details.getDropOff().getLongitude()
            ));
        }

        tripDetails.put("estimatedDistanceKm", details.getEstimatedDistanceKm());
        tripDetails.put("estimatedDurationMinutes", details.getEstimatedDurationMinutes());

        return tripDetails;
    }

    private Map<String, Object> createFareInfoMap(BiddingSession session) {
        if (session.getFareEstimate() == null) return Map.of();

        BiddingSession.FareEstimate fare = session.getFareEstimate();
        return Map.of(
            "suggestedFare", fare.getSuggestedFare(),
            "minFare", fare.getMinFare(),
            "maxFare", fare.getMaxFare(),
            "currency", fare.getCurrency()
        );
    }

    private Map<String, Object> createDriverBidMap(DriverBid driverBid) {
        Map<String, Object> bidMap = new HashMap<>();
        bidMap.put("driverId", driverBid.getDriverId());
        bidMap.put("proposedFare", driverBid.getProposedFare());
        bidMap.put("estimatedArrivalMinutes", driverBid.getEstimatedArrivalMinutes());
        bidMap.put("driverMessage", driverBid.getDriverMessage());
        bidMap.put("additionalServices", driverBid.getAdditionalServices());

        if (driverBid.getCurrentLocation() != null) {
            bidMap.put("currentLocation", Map.of(
                "latitude", driverBid.getCurrentLocation().getLatitude(),
                "longitude", driverBid.getCurrentLocation().getLongitude(),
                "updatedAt", driverBid.getCurrentLocation().getUpdatedAt().toString()
            ));
        }

        return bidMap;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WebSocketMessage {
        private String type;
        private String targetUserId;
        private String targetUserType;
        private Map<String, Object> payload;
        private LocalDateTime timestamp;
        private String sourceService;
    }
}