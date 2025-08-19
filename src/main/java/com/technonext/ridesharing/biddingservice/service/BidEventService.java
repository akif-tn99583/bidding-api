package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.model.entity.BidEvent;
import com.technonext.ridesharing.biddingservice.model.enums.BidResponseType;
import com.technonext.ridesharing.biddingservice.model.enums.CancellationReason;
import com.technonext.ridesharing.biddingservice.model.enums.SelectionMethod;
import com.technonext.ridesharing.biddingservice.repository.BidEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BidEventService {

    private final BidEventRepository bidEventRepository;

    public void logBidInitiated(String biddingId, String riderId, int driversCount) {
        Map<String, String> details = new HashMap<>();
        details.put("drivers_invited", String.valueOf(driversCount));
        details.put("initiated_at", LocalDateTime.now().toString());

        createEvent(biddingId, "BID_INITIATED", riderId, "RIDER", details,
            "Bidding session initiated with " + driversCount + " drivers");
    }

    public void logDriverBidSubmitted(String biddingId, String driverId, BigDecimal proposedFare) {
        Map<String, String> details = new HashMap<>();
        details.put("proposed_fare", proposedFare.toString());
        details.put("submitted_at", LocalDateTime.now().toString());

        createEvent(biddingId, "DRIVER_BID_SUBMITTED", driverId, "DRIVER", details,
            "Driver submitted bid with fare: " + proposedFare);
    }

    public void logCounterBidSent(String biddingId, String riderId, BigDecimal counterFare) {
        Map<String, String> details = new HashMap<>();
        details.put("counter_fare", counterFare.toString());
        details.put("sent_at", LocalDateTime.now().toString());

        createEvent(biddingId, "COUNTER_BID_SENT", riderId, "RIDER", details,
            "Rider sent counter bid with fare: " + counterFare);
    }

    public void logCounterBidResponse(String biddingId, String driverId, BidResponseType responseType) {
        Map<String, String> details = new HashMap<>();
        details.put("response_type", responseType.name());
        details.put("responded_at", LocalDateTime.now().toString());

        createEvent(biddingId, "COUNTER_BID_RESPONSE", driverId, "DRIVER", details,
            "Driver responded to counter bid: " + responseType.name());
    }

    public void logDriverSelected(String biddingId, String driverId, BigDecimal finalFare,
                                  SelectionMethod selectionMethod) {
        Map<String, String> details = new HashMap<>();
        details.put("selected_driver_id", driverId);
        details.put("final_fare", finalFare.toString());
        details.put("selection_method", selectionMethod.name());
        details.put("selected_at", LocalDateTime.now().toString());

        createEvent(biddingId, "DRIVER_SELECTED", driverId, "SYSTEM", details,
            "Driver selected for trip via " + selectionMethod.name() + " with fare: " + finalFare);
    }

    public void logAutoAccept(String biddingId, String driverId, BigDecimal fare) {
        Map<String, String> details = new HashMap<>();
        details.put("auto_accepted_driver", driverId);
        details.put("accepted_fare", fare.toString());
        details.put("auto_accepted_at", LocalDateTime.now().toString());

        createEvent(biddingId, "AUTO_ACCEPTED", driverId, "SYSTEM", details,
            "Bid auto-accepted from driver: " + driverId + " with fare: " + fare);
    }

    public void logBiddingCancelled(String biddingId, String cancelledBy, CancellationReason reason) {
        Map<String, String> details = new HashMap<>();
        details.put("cancellation_reason", reason.name());
        details.put("cancelled_by", cancelledBy);
        details.put("cancelled_at", LocalDateTime.now().toString());

        createEvent(biddingId, "BIDDING_CANCELLED", cancelledBy, "SYSTEM", details,
            "Bidding session cancelled: " + reason.name());
    }

    public void logBidTimeout(String biddingId) {
        Map<String, String> details = new HashMap<>();
        details.put("timeout_reason", "TIME_EXPIRED");
        details.put("timed_out_at", LocalDateTime.now().toString());

        createEvent(biddingId, "BID_TIMEOUT", null, "SYSTEM", details,
            "Bidding session timed out");
    }

    public void logDriverLocationUpdate(String biddingId, String driverId, Integer updatedEta) {
        Map<String, String> details = new HashMap<>();
        details.put("updated_eta", updatedEta != null ? updatedEta.toString() : "null");
        details.put("updated_at", LocalDateTime.now().toString());

        createEvent(biddingId, "DRIVER_LOCATION_UPDATED", driverId, "DRIVER", details,
            "Driver updated location" + (updatedEta != null ? " with ETA: " + updatedEta + " minutes" : ""));
    }

    public void logAutoAcceptDisabled(String biddingId, String riderId, String reason) {
        Map<String, String> details = new HashMap<>();
        details.put("disable_reason", reason != null ? reason : "");
        details.put("disabled_at", LocalDateTime.now().toString());

        createEvent(biddingId, "AUTO_ACCEPT_DISABLED", riderId, "RIDER", details,
            "Rider disabled auto-accept" + (reason != null ? ": " + reason : ""));
    }

    public void logBidTimeoutWarning(String biddingId, String recipientId, int secondsRemaining) {
        Map<String, String> details = new HashMap<>();
        details.put("seconds_remaining", String.valueOf(secondsRemaining));
        details.put("warning_sent_at", LocalDateTime.now().toString());
        details.put("recipient_id", recipientId);

        createEvent(biddingId, "BID_TIMEOUT_WARNING", recipientId, "SYSTEM", details,
            "Timeout warning sent - " + secondsRemaining + " seconds remaining");
    }

    public void logBidExtended(String biddingId, String extendedBy, int additionalSeconds) {
        Map<String, String> details = new HashMap<>();
        details.put("additional_seconds", String.valueOf(additionalSeconds));
        details.put("extended_by", extendedBy);
        details.put("extended_at", LocalDateTime.now().toString());

        createEvent(biddingId, "BID_EXTENDED", extendedBy, "SYSTEM", details,
            "Bidding timeout extended by " + additionalSeconds + " seconds");
    }

    public void logDriverBidWithdrawn(String biddingId, String driverId, String reason) {
        Map<String, String> details = new HashMap<>();
        details.put("withdrawal_reason", reason != null ? reason : "");
        details.put("withdrawn_at", LocalDateTime.now().toString());

        createEvent(biddingId, "DRIVER_BID_WITHDRAWN", driverId, "DRIVER", details,
            "Driver withdrew bid" + (reason != null ? ": " + reason : ""));
    }

    public List<BidEvent> getBidHistory(String biddingId) {
        return bidEventRepository.findByBiddingIdOrderByTimestampAsc(biddingId);
    }

    public List<BidEvent> getBidEventsByType(String biddingId, String eventType) {
        return bidEventRepository.findByBiddingIdAndEventTypeOrderByTimestampAsc(biddingId, eventType);
    }

    public List<BidEvent> getRecentBidEvents(String biddingId, int limit) {
        List<BidEvent> allEvents = bidEventRepository.findByBiddingIdOrderByTimestampAsc(biddingId);
        return allEvents.size() <= limit ? allEvents :
            allEvents.subList(Math.max(0, allEvents.size() - limit), allEvents.size());
    }

    private void createEvent(String biddingId, String eventType, String actorId, String actorType,
                             Map<String, String> details, String description) {
        try {
            BidEvent event = BidEvent.builder()
                .id(UUID.randomUUID().toString())
                .biddingId(biddingId)
                .eventType(eventType)
                .actorId(actorId)
                .actorType(actorType)
                .eventDetails(details)
                .description(description)
                .timestamp(LocalDateTime.now())
                .build();

            bidEventRepository.save(event);
            log.debug("Logged event: {} for bidding: {} by {}", eventType, biddingId, actorId);

        } catch (Exception e) {
            log.error("Failed to log event: {} for bidding: {}", eventType, biddingId, e);
            // Don't throw exception as this is logging - shouldn't break the main flow
        }
    }

    public void logDriverBidWithdrawal(String biddingId, String driverId, String withdrawalReason) {
        Map<String, String> details = new HashMap<>();
        details.put("withdrawal_reason", withdrawalReason != null ? withdrawalReason : "");

        createEvent(biddingId, "DRIVER_BID_WITHDRAWN", driverId, "DRIVER", details,
            "Driver withdrew their bid");
    }

    public void logBidTimeoutExtension(String biddingId, String riderId, Integer additionalSeconds, String reason) {
        Map<String, String> details = new HashMap<>();
        details.put("additional_seconds", additionalSeconds != null ? additionalSeconds.toString() : "0");
        details.put("extension_reason", reason != null ? reason : "");

        createEvent(biddingId, "BID_TIMEOUT_EXTENDED", riderId, "RIDER", details,
            "Rider extended bidding timeout");
    }
}