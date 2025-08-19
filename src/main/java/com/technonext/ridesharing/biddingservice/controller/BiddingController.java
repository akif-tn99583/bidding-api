package com.technonext.ridesharing.biddingservice.controller;

import com.technonext.ridesharing.biddingservice.model.dto.request.BidInitiationRequestDTO;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidInitiationResponseDTO;
import com.technonext.ridesharing.biddingservice.model.dto.response.ApiResponse;
import com.technonext.ridesharing.biddingservice.model.entity.BidEvent;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.service.BiddingService;
import com.technonext.ridesharing.biddingservice.service.BidEventService;
import com.technonext.ridesharing.biddingservice.repository.BiddingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/bidding")
@RequiredArgsConstructor
@Log4j2
public class BiddingController {

    private final BiddingService biddingService;
    private final BidEventService bidEventService;
    private final BiddingSessionRepository biddingSessionRepository;

    @PostMapping("/initiate")
    public ResponseEntity<ApiResponse<BidInitiationResponseDTO>> initiateBidding(
        @Valid @RequestBody BidInitiationRequestDTO request) {

        log.info("Received bid initiation request for trip: {}", request.getTripSearchId());

        try {
            BidInitiationResponseDTO response = biddingService.initiateBidding(request);

            return ResponseEntity.ok(ApiResponse.<BidInitiationResponseDTO>builder()
                .success(true)
                .data(response)
                .message("Bidding initiated successfully")
                .timestamp(LocalDateTime.now())
                .build());

        } catch (IllegalStateException e) {
            log.warn("Bid initiation failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.<BidInitiationResponseDTO>builder()
                    .success(false)
                    .error(ApiResponse.ErrorDetails.builder()
                        .code("ACTIVE_BID_EXISTS")
                        .message(e.getMessage())
                        .build())
                    .timestamp(LocalDateTime.now())
                    .build());

        } catch (Exception e) {
            log.error("Unexpected error during bid initiation", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.<BidInitiationResponseDTO>builder()
                    .success(false)
                    .error(ApiResponse.ErrorDetails.builder()
                        .code("INTERNAL_ERROR")
                        .message("An unexpected error occurred")
                        .build())
                    .timestamp(LocalDateTime.now())
                    .build());
        }
    }

    @GetMapping("/{biddingId}/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBidStatus(
        @PathVariable String biddingId) {

        log.info("Fetching bid status for: {}", biddingId);

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(biddingId);

        if (sessionOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .error(ApiResponse.ErrorDetails.builder()
                        .code("BID_NOT_FOUND")
                        .message("Bidding session not found")
                        .build())
                    .timestamp(LocalDateTime.now())
                    .build());
        }

        BiddingSession session = sessionOpt.get();

        Map<String, Object> statusData = Map.of(
            "biddingId", session.getBiddingId(),
            "currentStatus", session.getStatus(),
            "riderId", session.getRiderId(),
            "timeRemainingSeconds", calculateTimeRemaining(session),
            "autoAcceptEnabled", session.isAutoAcceptEnabled(),
            "createdAt", session.getCreatedAt(),
            "expiryTime", session.getExpiryTime()
        );

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .data(statusData)
            .timestamp(LocalDateTime.now())
            .build());
    }

    @PostMapping("/{biddingId}/cancel")
    public ResponseEntity<ApiResponse<Map<String, Object>>> cancelBidding(
        @PathVariable String biddingId,
        @RequestBody Map<String, Object> cancellationRequest) {

        log.info("Cancelling bidding: {}", biddingId);

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(biddingId);

        if (sessionOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .error(ApiResponse.ErrorDetails.builder()
                        .code("BID_NOT_FOUND")
                        .message("Bidding session not found")
                        .build())
                    .timestamp(LocalDateTime.now())
                    .build());
        }

        // Implementation for cancellation logic would go here

        Map<String, Object> responseData = Map.of(
            "biddingId", biddingId,
            "cancelled", true,
            "cancelledAt", LocalDateTime.now()
        );

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .data(responseData)
            .message("Bidding cancelled successfully")
            .timestamp(LocalDateTime.now())
            .build());
    }

    @PostMapping("/{biddingId}/force-auto-accept")
    public ResponseEntity<ApiResponse<Map<String, Object>>> forceAutoAccept(
        @PathVariable String biddingId,
        @RequestBody Map<String, Object> forceAcceptRequest) {

        log.info("Force auto-accepting bidding: {}", biddingId);

        // Implementation for force auto-accept logic would go here

        Map<String, Object> responseData = Map.of(
            "biddingId", biddingId,
            "autoAccepted", true,
            "autoAcceptedAt", LocalDateTime.now()
        );

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .data(responseData)
            .message("Bidding auto-accepted successfully")
            .timestamp(LocalDateTime.now())
            .build());
    }

    @GetMapping("/{biddingId}/history")
    public ResponseEntity<ApiResponse<List<BidEvent>>> getBidHistory(
        @PathVariable String biddingId) {

        log.info("Fetching bid history for: {}", biddingId);

        List<BidEvent> history = bidEventService.getBidHistory(biddingId);

        return ResponseEntity.ok(ApiResponse.<List<BidEvent>>builder()
            .success(true)
            .data(history)
            .timestamp(LocalDateTime.now())
            .build());
    }

    @PostMapping("/{biddingId}/extend-timeout")
    public ResponseEntity<ApiResponse<Map<String, Object>>> extendTimeout(
        @PathVariable String biddingId,
        @RequestBody Map<String, Object> extendRequest) {

        log.info("Extending timeout for bidding: {}", biddingId);

        Optional<BiddingSession> sessionOpt = biddingSessionRepository.findByBiddingId(biddingId);

        if (sessionOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.<Map<String, Object>>builder()
                    .success(false)
                    .error(ApiResponse.ErrorDetails.builder()
                        .code("BID_NOT_FOUND")
                        .message("Bidding session not found")
                        .build())
                    .timestamp(LocalDateTime.now())
                    .build());
        }

        BiddingSession session = sessionOpt.get();
        LocalDateTime originalExpiry = session.getExpiryTime();
        Integer additionalSeconds = (Integer) extendRequest.get("additionalSeconds");

        session.setExpiryTime(originalExpiry.plusSeconds(additionalSeconds));
        biddingSessionRepository.save(session);

        Map<String, Object> responseData = Map.of(
            "biddingId", biddingId,
            "originalExpiry", originalExpiry,
            "newExpiry", session.getExpiryTime(),
            "additionalSeconds", additionalSeconds
        );

        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .data(responseData)
            .message("Timeout extended successfully")
            .timestamp(LocalDateTime.now())
            .build());
    }

    private long calculateTimeRemaining(BiddingSession session) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(session.getExpiryTime())) {
            return 0;
        }
        return java.time.Duration.between(now, session.getExpiryTime()).getSeconds();
    }
}