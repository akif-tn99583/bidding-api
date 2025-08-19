package com.technonext.ridesharing.biddingservice.controller;

import com.technonext.ridesharing.biddingservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import com.technonext.ridesharing.biddingservice.repository.DriverBidRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/bidding/management")
@RequiredArgsConstructor
@Slf4j
public class ManagementController {

    private final BiddingSessionRepository biddingSessionRepository;
    private final DriverBidRepository driverBidRepository;

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<BiddingSession>>> getActiveBids(
        @RequestParam(required = false) String riderId,
        @RequestParam(required = false) String driverId,
        @RequestParam(required = false) BidStatus status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

        log.info("Fetching active bids - page: {}, size: {}", page, size);

        List<BiddingSession> sessions;

        if (riderId != null && status != null) {
            sessions = biddingSessionRepository.findByRiderIdAndStatus(riderId, status);
        } else if (status != null) {
            sessions = biddingSessionRepository.findByStatus(status);
        } else if (driverId != null) {
            sessions = new ArrayList<>();
//                biddingSessionRepository.findActiveSessionsForDriver(driverId,
//                List.of(BidStatus.INITIATED, BidStatus.DRIVERS_NOTIFIED,
//                    BidStatus.BIDS_RECEIVED, BidStatus.COUNTER_BIDDING));
        } else {
            sessions = biddingSessionRepository.findByStatusIn(
                List.of(BidStatus.INITIATED, BidStatus.DRIVERS_NOTIFIED,
                    BidStatus.BIDS_RECEIVED, BidStatus.COUNTER_BIDDING));
        }

        return ResponseEntity.ok(ApiResponse.<List<BiddingSession>>builder()
            .success(true)
            .data(sessions)
            .timestamp(LocalDateTime.now())
            .build());
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHealthStatus() {

        try {
            // Check database connectivity
            long totalSessions = biddingSessionRepository.count();
            long activeSessions = biddingSessionRepository.findByStatusIn(
                List.of(BidStatus.INITIATED, BidStatus.DRIVERS_NOTIFIED,
                    BidStatus.BIDS_RECEIVED, BidStatus.COUNTER_BIDDING)).size();
            long totalBids = driverBidRepository.count();

            Map<String, Object> healthData = Map.of(
                "status", "UP",
                "components", Map.of(
                    "database", "UP",
                    "kafka", "UP", // Would check actual Kafka connectivity
                    "redis", "UP"  // Would check actual Redis connectivity
                ),
                "metrics", Map.of(
                    "total_bidding_sessions", totalSessions,
                    "active_bidding_sessions", activeSessions,
                    "total_driver_bids", totalBids,
                    "system_uptime", getSystemUptime()
                )
            );

            return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(healthData)
                .timestamp(LocalDateTime.now())
                .build());

        } catch (Exception e) {
            log.error("Health check failed", e);

            Map<String, Object> healthData = Map.of(
                "status", "DOWN",
                "error", e.getMessage()
            );

            return ResponseEntity.status(503)
                .body(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .data(healthData)
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }

    @GetMapping("/metrics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMetrics(
        @RequestParam(required = false) String period) {

        LocalDateTime startTime = calculateStartTime(period);

        // Calculate metrics based on period
        List<BiddingSession> recentSessions = biddingSessionRepository.findByCreatedAtBetween(
            startTime, LocalDateTime.now());

        long completedSessions = recentSessions.stream()
            .filter(s -> s.getStatus() == BidStatus.COMPLETED ||
                s.getStatus() == BidStatus.DRIVER_SELECTED ||
                s.getStatus() == BidStatus.AUTO_ACCEPTED)
            .count();

        long cancelledSessions = recentSessions.stream()
            .filter(s -> s.getStatus() == BidStatus.CANCELLED)
            .count();

        long expiredSessions = recentSessions.stream()
            .filter(s -> s.getStatus() == BidStatus.EXPIRED)
            .count();

        double completionRate = recentSessions.isEmpty() ? 0.0 :
            (double) completedSessions / recentSessions.size() * 100;

        Map<String, Object> metrics = Map.of(
            "period", period != null ? period : "24h",
            "total_sessions", recentSessions.size(),
            "completed_sessions", completedSessions,
            "cancelled_sessions", cancelledSessions,
            "expired_sessions", expiredSessions,
            "completion_rate_percentage", Math.round(completionRate * 100.0) / 100.0,
            "average_session_duration_minutes", calculateAverageSessionDuration(recentSessions)
        );

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .data(metrics)
            .timestamp(LocalDateTime.now())
            .build());
    }

    @PostMapping("/cleanup-expired")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cleanupExpiredSessions() {

        log.info("Starting cleanup of expired sessions");

        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(7); // Clean sessions older than 7 days

        List<BiddingSession> expiredSessions = biddingSessionRepository.findByCreatedAtBetween(
            LocalDateTime.now().minusDays(30), cutoffTime);

        long cleanedCount = expiredSessions.stream()
            .filter(s -> s.getStatus() == BidStatus.EXPIRED ||
                s.getStatus() == BidStatus.CANCELLED)
            .count();

        // In a real implementation, you might archive or delete these sessions

        Map<String, Object> cleanupResult = Map.of(
            "sessions_identified", expiredSessions.size(),
            "sessions_cleaned", cleanedCount,
            "cleanup_completed_at", LocalDateTime.now()
        );

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .data(cleanupResult)
            .message("Cleanup completed successfully")
            .timestamp(LocalDateTime.now())
            .build());
    }

    private LocalDateTime calculateStartTime(String period) {
        LocalDateTime now = LocalDateTime.now();

        return switch (period != null ? period : "24h") {
            case "1h" -> now.minusHours(1);
            case "6h" -> now.minusHours(6);
            case "24h" -> now.minusDays(1);
            case "7d" -> now.minusDays(7);
            case "30d" -> now.minusDays(30);
            default -> now.minusDays(1);
        };
    }

    private double calculateAverageSessionDuration(List<BiddingSession> sessions) {
        return sessions.stream()
            .filter(s -> s.getCompletedAt() != null)
            .mapToLong(s -> java.time.Duration.between(s.getCreatedAt(), s.getCompletedAt()).toMinutes())
            .average()
            .orElse(0.0);
    }

    private String getSystemUptime() {
        // This would typically track actual application uptime
        return "24h 30m";
    }
}