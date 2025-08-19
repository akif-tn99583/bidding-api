// File: AutoAcceptService.java
package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.DriverBid;
import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.enums.BidCompletionStatus;
import com.technonext.ridesharing.biddingservice.model.enums.SelectionMethod;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AutoAcceptService {

    private final BiddingSessionRepository biddingSessionRepository;
    private final KafkaNotificationService kafkaNotificationService;
    private final BidEventService bidEventService;
    private final TripFinderNotificationService tripFinderNotificationService;

    public boolean checkAndProcessAutoAccept(BiddingSession session, DriverBid driverBid) {
        if (!session.isAutoAcceptEnabled()) {
            log.debug("Auto-accept disabled for bidding: {}", session.getBiddingId());
            return false;
        }

        if (driverBid.getProposedFare().compareTo(session.getAutoAcceptMaxFare()) <= 0) {
            log.info("Auto-accepting bid from driver {} for bidding {} - fare {} is within limit {}",
                driverBid.getDriverId(), session.getBiddingId(),
                driverBid.getProposedFare(), session.getAutoAcceptMaxFare());

            processAutoAccept(session, driverBid);
            return true;
        }

        log.debug("Bid from driver {} not auto-accepted - fare {} exceeds limit {}",
            driverBid.getDriverId(), driverBid.getProposedFare(), session.getAutoAcceptMaxFare());
        return false;
    }

    private void processAutoAccept(BiddingSession session, DriverBid driverBid) {
        try {
            // Update session for auto-accept
            session.setSelectedDriverId(driverBid.getDriverId());
            session.setFinalAgreedFare(driverBid.getProposedFare());
            session.setSelectionMethod(SelectionMethod.AUTO_ACCEPTED);
            session.setStatus(BidStatus.AUTO_ACCEPTED);
            session.setCompletionStatus(BidCompletionStatus.AUTO_ACCEPTED);
            session.setCompletedAt(LocalDateTime.now());
            session.setTripHandoverToken(generateHandoverToken());

            // Save updated session
            biddingSessionRepository.save(session);

            // Log the auto-accept event
            bidEventService.logAutoAccept(session.getBiddingId(), driverBid.getDriverId(),
                driverBid.getProposedFare());

            // Send notifications via Kafka
            kafkaNotificationService.sendAutoAcceptNotification(session, driverBid);
            kafkaNotificationService.sendBidCompletedNotification(session);

            // Notify Trip Finder
            tripFinderNotificationService.notifyAutoAccept(session, driverBid);

            log.info("Successfully auto-accepted bid for bidding: {} with driver: {}",
                session.getBiddingId(), driverBid.getDriverId());

        } catch (Exception e) {
            log.error("Error during auto-accept processing for bidding: {} with driver: {}",
                session.getBiddingId(), driverBid.getDriverId(), e);
            throw new RuntimeException("Failed to process auto-accept", e);
        }
    }

    private String generateHandoverToken() {
        return "handover-token-" + UUID.randomUUID().toString();
    }
}