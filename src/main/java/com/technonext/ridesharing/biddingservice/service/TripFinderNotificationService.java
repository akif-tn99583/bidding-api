package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.model.dto.response.BidCompletionResponseDTO;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.DriverBid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripFinderNotificationService {

    private final RestTemplate restTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${trip-finder.webhook.url:http://localhost:8081}")
    private String tripFinderWebhookUrl;

    @Value("${trip-finder.webhook.enabled:true}")
    private boolean webhookEnabled;

    @Value("${trip-finder.service.token:service-token-placeholder}")
    private String serviceToken;

    private static final String TRIP_BIDDING_COMPLETED_TOPIC = "trip-bidding-completed";
    private static final String WEBHOOK_ENDPOINT = "/api/v1/trips/bidding-completed";

    @Retryable(value = {RestClientException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void notifyDriverSelected(BiddingSession session) {
        log.info("Notifying Trip Finder about driver selection for bidding: {}", session.getBiddingId());

        try {
            if (webhookEnabled) {
                sendWebhookNotification(session);
            } else {
                log.info("Webhook disabled, using Kafka notification for bidding: {}", session.getBiddingId());
                sendKafkaNotification(session);
            }
        } catch (Exception e) {
            log.error("Primary notification failed for bidding: {}, using Kafka fallback", session.getBiddingId(), e);
            sendKafkaNotification(session);
        }
    }

    @Retryable(value = {RestClientException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void notifyAutoAccept(BiddingSession session, DriverBid driverBid) {
        log.info("Notifying Trip Finder about auto-accept for bidding: {} with driver: {}",
            session.getBiddingId(), driverBid.getDriverId());

        try {
            if (webhookEnabled) {
                sendWebhookNotification(session);
            } else {
                log.info("Webhook disabled, using Kafka notification for auto-accept: {}", session.getBiddingId());
                sendKafkaNotification(session);
            }
        } catch (Exception e) {
            log.error("Auto-accept notification failed for bidding: {}, using Kafka fallback", session.getBiddingId(), e);
            sendKafkaNotification(session);
        }
    }

    private void sendWebhookNotification(BiddingSession session) {
        try {
            BidCompletionResponseDTO payload = buildBidCompletionResponse(session);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + serviceToken);
            headers.set("X-Service-Name", "bidding-service");
            headers.set("X-Request-ID", java.util.UUID.randomUUID().toString());

            HttpEntity<BidCompletionResponseDTO> request = new HttpEntity<>(payload, headers);

            String webhookUrl = tripFinderWebhookUrl + WEBHOOK_ENDPOINT;
            ResponseEntity<Map> response = restTemplate.postForEntity(webhookUrl, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully notified Trip Finder via webhook for bidding: {}", session.getBiddingId());
            } else {
                log.warn("Trip Finder webhook returned non-success status: {} for bidding: {}",
                    response.getStatusCode(), session.getBiddingId());
                throw new RuntimeException("Webhook failed with status: " + response.getStatusCode());
            }

        } catch (RestClientException e) {
            log.error("REST client error during webhook notification for bidding: {}", session.getBiddingId(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during webhook notification for bidding: {}", session.getBiddingId(), e);
            throw new RuntimeException("Webhook notification failed", e);
        }
    }

    private void sendKafkaNotification(BiddingSession session) {
        try {
            BidCompletionResponseDTO payload = buildBidCompletionResponse(session);

            kafkaTemplate.send(TRIP_BIDDING_COMPLETED_TOPIC, session.getBiddingId(), payload);
            log.info("Successfully sent Trip Finder notification via Kafka for bidding: {}", session.getBiddingId());

        } catch (Exception e) {
            log.error("Failed to send Kafka notification to Trip Finder for bidding: {}", session.getBiddingId(), e);
            throw new RuntimeException("Kafka notification failed", e);
        }
    }

    private BidCompletionResponseDTO buildBidCompletionResponse(BiddingSession session) {
        return BidCompletionResponseDTO.builder()
            .biddingId(session.getBiddingId())
            .tripSearchId(session.getTripSearchId())
            .completionStatus(session.getCompletionStatus())
            .riderId(session.getRiderId())
            .selectedDriver(session.getSelectedDriverId() != null ?
                BidCompletionResponseDTO.SelectedDriverDTO.builder()
                    .driverId(session.getSelectedDriverId())
                    .build() : null)
            .finalTripDetails(BidCompletionResponseDTO.FinalTripDetailsDTO.builder()
                .agreedFare(session.getFinalAgreedFare())
                .currency(session.getFareEstimate() != null ? session.getFareEstimate().getCurrency() : "BDT")
                .estimatedDurationMinutes(session.getTripDetails() != null ?
                    session.getTripDetails().getEstimatedDurationMinutes() : null)
                .estimatedDistanceKm(session.getTripDetails() != null ?
                    session.getTripDetails().getEstimatedDistanceKm() : null)
                .pickupEtaMinutes(session.getTripDetails() != null ?
                    session.getTripDetails().getPickupEtaMinutes() : null)
                .appliedPromo(session.getPromoDetails() != null && session.getPromoDetails().isHasPromo() ?
                    BidCompletionResponseDTO.AppliedPromoDTO.builder()
                        .promoCode(session.getPromoDetails().getPromoCode())
                        .discountAmount(session.getPromoDetails().getDiscountValue())
                        .finalFareAfterDiscount(session.getPromoDetails().getFinalFareAfterPromo())
                        .build() : null)
                .build())
            .bidSummary(BidCompletionResponseDTO.BidSummaryDTO.builder()
                .totalDriversInvited(session.getInvitedDriverIds() != null ?
                    session.getInvitedDriverIds().size() : 0)
                .selectionMethod(session.getSelectionMethod())
                .build())
            .tripHandoverToken(session.getTripHandoverToken())
            .completedAt(session.getCompletedAt())
            .build();
    }

    public void notifyBiddingCancelled(BiddingSession session, String cancellationReason) {
        log.info("Notifying Trip Finder about bidding cancellation: {} with reason: {}",
            session.getBiddingId(), cancellationReason);

        try {
            // Create a specific cancellation payload
            Map<String, Object> cancellationPayload = Map.of(
                "biddingId", session.getBiddingId(),
                "tripSearchId", session.getTripSearchId(),
                "status", "CANCELLED",
                "cancellationReason", cancellationReason,
                "cancelledAt", session.getCompletedAt() != null ? session.getCompletedAt().toString() : ""
            );

            if (webhookEnabled) {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("Authorization", "Bearer " + serviceToken);

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(cancellationPayload, headers);

                String cancellationUrl = tripFinderWebhookUrl + "/api/v1/trips/bidding-cancelled";
                ResponseEntity<Map> response = restTemplate.postForEntity(cancellationUrl, request, Map.class);

                if (response.getStatusCode().is2xxSuccessful()) {
                    log.info("Successfully notified Trip Finder about cancellation via webhook for bidding: {}",
                        session.getBiddingId());
                } else {
                    log.warn("Cancellation webhook returned status: {} for bidding: {}",
                        response.getStatusCode(), session.getBiddingId());
                }
            } else {
                kafkaTemplate.send("trip-bidding-cancelled", session.getBiddingId(), cancellationPayload);
                log.info("Sent cancellation notification via Kafka for bidding: {}", session.getBiddingId());
            }

        } catch (Exception e) {
            log.error("Failed to notify Trip Finder about cancellation for bidding: {}", session.getBiddingId(), e);
            // Don't throw exception for cancellation notification failures
        }
    }

    public boolean isWebhookHealthy() {
        try {
            String healthUrl = tripFinderWebhookUrl + "/actuator/health";
            ResponseEntity<Map> response = restTemplate.getForEntity(healthUrl, Map.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            log.debug("Trip Finder webhook health check failed", e);
            return false;
        }
    }
}