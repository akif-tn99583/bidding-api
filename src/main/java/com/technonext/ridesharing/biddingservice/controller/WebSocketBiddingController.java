package com.technonext.ridesharing.biddingservice.controller;

import com.technonext.ridesharing.biddingservice.model.dto.websocket.*;
import com.technonext.ridesharing.biddingservice.service.BiddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketBiddingController {

    private final BiddingService biddingService;

    @KafkaListener(topics = "driver-bid-submitted")
    public void handleDriverBidSubmission(DriverBidSubmissionDTO bidSubmission) {
        log.info("Received driver bid submission via Kafka: {}", bidSubmission.getBiddingId());

        try {
            biddingService.handleDriverBidSubmission(bidSubmission);
        } catch (Exception e) {
            log.error("Error processing driver bid submission", e);
        }
    }

    @KafkaListener(topics = "rider-counter-bid-sent")
    public void handleRiderCounterBid(RiderCounterBidDTO counterBid) {
        log.info("Received rider counter bid via Kafka: {}", counterBid.getBiddingId());

        try {
            biddingService.handleRiderCounterBid(counterBid);
        } catch (Exception e) {
            log.error("Error processing rider counter bid", e);
        }
    }

    @KafkaListener(topics = "driver-counter-bid-response")
    public void handleDriverCounterBidResponse(DriverCounterBidResponseDTO response) {
        log.info("Received driver counter bid response via Kafka: {}", response.getBiddingId());

        try {
            biddingService.handleDriverCounterBidResponse(response);
        } catch (Exception e) {
            log.error("Error processing driver counter bid response", e);
        }
    }

    @KafkaListener(topics = "rider-driver-selected")
    public void handleRiderDriverSelection(RiderBidSelectionDTO selection) {
        log.info("Received rider driver selection via Kafka: {}", selection.getBiddingId());

        try {
            biddingService.handleRiderDriverSelection(selection);
        } catch (Exception e) {
            log.error("Error processing rider driver selection", e);
        }
    }

    @KafkaListener(topics = "bidding-cancelled")
    public void handleBiddingCancellation(BidCancellationDTO cancellation) {
        log.info("Received bidding cancellation via Kafka: {}", cancellation.getBiddingId());

        try {
            biddingService.handleBiddingCancellation(cancellation);
        } catch (Exception e) {
            log.error("Error processing bidding cancellation", e);
        }
    }
}

// File: ManagementController.java
