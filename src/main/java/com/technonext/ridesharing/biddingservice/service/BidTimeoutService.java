package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.DriverBid;
import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.enums.BidCompletionStatus;
import com.technonext.ridesharing.biddingservice.model.enums.CancellationReason;
import com.technonext.ridesharing.biddingservice.model.enums.SelectionMethod;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import com.technonext.ridesharing.biddingservice.repository.DriverBidRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class BidTimeoutService {

    private final BiddingSessionRepository biddingSessionRepository;
    private final DriverBidRepository driverBidRepository;
    private final KafkaNotificationService kafkaNotificationService;
    private final BidEventService bidEventService;
    private final TripFinderNotificationService tripFinderNotificationService;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String ACTIVE_BIDS_KEY = "active_bids:";
    private static final String EXPIRY_INDEX_KEY = "expiry_index:";

    @Scheduled(fixedDelay = 5000) // Check every 5 seconds
    @Transactional
    public void checkBidTimeouts() {
        try {
            LocalDateTime now = LocalDateTime.now();
            List<BiddingSession> expiredSessions = findExpiredSessionsOptimized(now);

            if (!expiredSessions.isEmpty()) {
                log.info("Found {} expired bidding sessions to process", expiredSessions.size());

                for (BiddingSession session : expiredSessions) {
                    try {
                        handleBidTimeout(session);
                        // Remove from Redis tracking
                        removeFromActiveTracking(session.getBiddingId());
                    } catch (Exception e) {
                        log.error("Error handling timeout for bidding session: {}", session.getBiddingId(), e);
                    }
                }
            }

        } catch (Exception e) {
            log.error("Error during bid timeout check", e);
        }
    }

    @Scheduled(fixedDelay = 10000) // Check every 10 seconds for warnings
    public void sendTimeoutWarnings() {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime warningThreshold = now.plusSeconds(10); // 10 seconds before expiry

            Set<String> activeBidIds = redisTemplate.keys(ACTIVE_BIDS_KEY + "*");

            for (String redisKey : activeBidIds) {
                try {
                    String biddingId = redisKey.replace(ACTIVE_BIDS_KEY, "");
                    Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(biddingId);

                    if (sessionOpt.isPresent()) {
                        BiddingSession session = sessionOpt.get();
                        if (session.getExpiryTime().isAfter(now) && session.getExpiryTime().isBefore(warningThreshold)) {
                            int secondsRemaining = (int) ChronoUnit.SECONDS.between(now, session.getExpiryTime());
                            sendTimeoutWarnings(session, secondsRemaining);
                        }
                    }
                } catch (Exception e) {
                    log.error("Error sending timeout warning for bidding session", e);
                }
            }

        } catch (Exception e) {
            log.error("Error during timeout warning check", e);
        }
    }

    private List<BiddingSession> findExpiredSessionsOptimized(LocalDateTime now) {
        List<BiddingSession> expiredSessions = new ArrayList<>();

        // First check Redis for active bidding sessions
        Set<String> activeBidIds = redisTemplate.keys(ACTIVE_BIDS_KEY + "*");

        for (String redisKey : activeBidIds) {
            try {
                String biddingId = redisKey.replace(ACTIVE_BIDS_KEY, "");
                String expiryTimeStr = redisTemplate.opsForValue().get(redisKey);

                if (expiryTimeStr != null) {
                    LocalDateTime expiryTime = LocalDateTime.parse(expiryTimeStr);
                    if (expiryTime.isBefore(now)) {
                        // Fetch from Cassandra and verify
                        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(biddingId);
                        if (sessionOpt.isPresent() && isSessionActive(sessionOpt.get())) {
                            expiredSessions.add(sessionOpt.get());
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Error processing expired session from Redis: {}", redisKey, e);
            }
        }

        return expiredSessions;
    }

    private boolean isSessionActive(BiddingSession session) {
        return List.of(
            BidStatus.INITIATED,
            BidStatus.DRIVERS_NOTIFIED,
            BidStatus.BIDS_RECEIVED,
            BidStatus.COUNTER_BIDDING
        ).contains(session.getStatus());
    }

    public void trackActiveBidding(String biddingId, LocalDateTime expiryTime) {
        try {
            String key = ACTIVE_BIDS_KEY + biddingId;
            long ttlSeconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), expiryTime) + 60; // Extra buffer
            redisTemplate.opsForValue().set(key, expiryTime.toString(), ttlSeconds, TimeUnit.SECONDS);

            log.debug("Added bidding session to timeout tracking: {}", biddingId);
        } catch (Exception e) {
            log.error("Failed to track active bidding session: {}", biddingId, e);
        }
    }

    public void removeFromActiveTracking(String biddingId) {
        try {
            String key = ACTIVE_BIDS_KEY + biddingId;
            redisTemplate.delete(key);
            log.debug("Removed bidding session from timeout tracking: {}", biddingId);
        } catch (Exception e) {
            log.error("Failed to remove bidding session from tracking: {}", biddingId, e);
        }
    }

    private void handleBidTimeout(BiddingSession session) {
        log.info("Handling timeout for bidding session: {}", session.getBiddingId());

        List<DriverBid> activeBids = driverBidRepository.findActiveBidsForBidding(session.getBiddingId());

        if (activeBids.isEmpty()) {
            expireBiddingWithNoBids(session);
        } else {
            handleTimeoutWithBids(session, activeBids);
        }
    }

    private void expireBiddingWithNoBids(BiddingSession session) {
        session.setStatus(BidStatus.EXPIRED);
        session.setCompletionStatus(BidCompletionStatus.NO_BIDS_RECEIVED);
        session.setCompletedAt(LocalDateTime.now());

        biddingSessionRepository.save(session);

        bidEventService.logBidTimeout(session.getBiddingId());
        kafkaNotificationService.sendBidCancelledNotification(session, CancellationReason.TIMEOUT);
        tripFinderNotificationService.notifyBiddingCancelled(session, "NO_BIDS_TIMEOUT");

        log.info("Expired bidding session {} - no bids received", session.getBiddingId());
    }

    private void handleTimeoutWithBids(BiddingSession session, List<DriverBid> activeBids) {
        Optional<DriverBid> selectedBid = Optional.empty();
        SelectionMethod selectionMethod = SelectionMethod.TIMEOUT_BEST_BID;

        if (session.isAutoAcceptEnabled()) {
            selectedBid = findBestBidWithinBudget(session, activeBids);
            if (selectedBid.isPresent()) {
                selectionMethod = SelectionMethod.AUTO_ACCEPTED;
                log.info("Auto-accepting best bid within budget for timeout - bidding: {}, driver: {}",
                    session.getBiddingId(), selectedBid.get().getDriverId());
            }
        }

        if (selectedBid.isEmpty()) {
            selectedBid = activeBids.stream()
                .min((b1, b2) -> b1.getProposedFare().compareTo(b2.getProposedFare()));

            if (selectedBid.isPresent()) {
                log.info("Selecting lowest fare bid for timeout - bidding: {}, driver: {}, fare: {}",
                    session.getBiddingId(), selectedBid.get().getDriverId(), selectedBid.get().getProposedFare());
            }
        }

        if (selectedBid.isPresent()) {
            acceptBidForTimeout(session, selectedBid.get(), selectionMethod);
        } else {
            expireBiddingWithNoBids(session);
        }
    }

    private void sendTimeoutWarnings(BiddingSession session, int secondsRemaining) {
        try {
            kafkaNotificationService.sendBidTimeoutWarning(session.getBiddingId(),
                session.getRiderId(), "RIDER", secondsRemaining);

            List<DriverBid> existingBids = driverBidRepository.findActiveBidsForBidding(session.getBiddingId());
            List<String> driversWithBids = existingBids.stream()
                .map(DriverBid::getDriverId)
                .toList();

            session.getInvitedDriverIds().stream()
                .filter(driverId -> !driversWithBids.contains(driverId))
                .forEach(driverId -> {
                    try {
                        kafkaNotificationService.sendBidTimeoutWarning(
                            session.getBiddingId(), driverId, "DRIVER", secondsRemaining);
                    } catch (Exception e) {
                        log.warn("Failed to send timeout warning to driver: {}", driverId, e);
                    }
                });

            bidEventService.logBidTimeoutWarning(session.getBiddingId(), session.getRiderId(), secondsRemaining);

        } catch (Exception e) {
            log.error("Error sending timeout warnings for bidding: {}", session.getBiddingId(), e);
        }
    }

    private Optional<DriverBid> findBestBidWithinBudget(BiddingSession session, List<DriverBid> bids) {
        return bids.stream()
            .filter(bid -> bid.getProposedFare().compareTo(session.getAutoAcceptMaxFare()) <= 0)
            .min((b1, b2) -> b1.getProposedFare().compareTo(b2.getProposedFare()));
    }

    private void acceptBidForTimeout(BiddingSession session, DriverBid bid, SelectionMethod method) {
        session.setSelectedDriverId(bid.getDriverId());
        session.setFinalAgreedFare(bid.getProposedFare());
        session.setSelectionMethod(method);
        session.setStatus(method == SelectionMethod.AUTO_ACCEPTED ? BidStatus.AUTO_ACCEPTED : BidStatus.DRIVER_SELECTED);
        session.setCompletionStatus(method == SelectionMethod.AUTO_ACCEPTED ?
            BidCompletionStatus.AUTO_ACCEPTED : BidCompletionStatus.DRIVER_SELECTED);
        session.setCompletedAt(LocalDateTime.now());
        session.setTripHandoverToken(generateHandoverToken());

        biddingSessionRepository.save(session);

        bidEventService.logDriverSelected(session.getBiddingId(), bid.getDriverId(),
            bid.getProposedFare(), method);

        kafkaNotificationService.sendBidCompletedNotification(session);
        tripFinderNotificationService.notifyDriverSelected(session);

        log.info("Selected driver {} for bidding {} due to timeout using method: {}",
            bid.getDriverId(), session.getBiddingId(), method);
    }

    public void extendBiddingTimeout(String biddingId, int additionalSeconds, String extendedBy) {
        try {
            Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(biddingId);

            if (sessionOpt.isPresent() && isSessionActive(sessionOpt.get())) {
                BiddingSession session = sessionOpt.get();
                LocalDateTime originalExpiry = session.getExpiryTime();
                LocalDateTime newExpiry = originalExpiry.plusSeconds(additionalSeconds);

                session.setExpiryTime(newExpiry);
                biddingSessionRepository.save(session);

                // Update Redis tracking
                trackActiveBidding(biddingId, newExpiry);

                bidEventService.logBidExtended(biddingId, extendedBy, additionalSeconds);

                log.info("Extended bidding timeout for {} by {} seconds. New expiry: {}",
                    biddingId, additionalSeconds, newExpiry);
            } else {
                log.warn("Cannot extend timeout for bidding {} - session not found or not active", biddingId);
            }

        } catch (Exception e) {
            log.error("Error extending timeout for bidding: {}", biddingId, e);
        }
    }

    private String generateHandoverToken() {
        return "handover-token-" + UUID.randomUUID().toString();
    }
}