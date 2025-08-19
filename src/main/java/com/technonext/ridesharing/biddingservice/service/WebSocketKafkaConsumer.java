// File: WebSocketKafkaConsumer.java
package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.model.dto.websocket.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketKafkaConsumer {

    private final BiddingService biddingService;

    @KafkaListener(topics = "driver-bid-submitted", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeDriverBidSubmitted(
        @Payload DriverBidSubmissionDTO bidSubmission,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Consumed driver bid submission from topic='{}', partition={}, offset={}, biddingId='{}', driverId='{}'",
            topic, partition, offset, bidSubmission.getBiddingId(), bidSubmission.getDriverId());

        try {
            biddingService.handleDriverBidSubmission(bidSubmission);
//            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged driver bid submission for biddingId='{}'",
                bidSubmission.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing driver bid submission for biddingId='{}', driverId='{}'",
                bidSubmission.getBiddingId(), bidSubmission.getDriverId(), e);
            // Don't acknowledge - message will be retried or sent to DLQ
            throw e;
        }
    }

    @KafkaListener(topics = "rider-counter-bid-sent", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeRiderCounterBid(
        @Payload RiderCounterBidDTO counterBid,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment) {

        log.info("Consumed rider counter bid from topic='{}', partition={}, offset={}, biddingId='{}', riderId='{}'",
            topic, partition, offset, counterBid.getBiddingId(), counterBid.getRiderId());

        try {
            biddingService.handleRiderCounterBid(counterBid);
            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged rider counter bid for biddingId='{}'",
                counterBid.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing rider counter bid for biddingId='{}', riderId='{}'",
                counterBid.getBiddingId(), counterBid.getRiderId(), e);
            throw e;
        }
    }

    @KafkaListener(topics = "driver-counter-bid-response", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeDriverCounterBidResponse(
        @Payload DriverCounterBidResponseDTO response,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment) {

        log.info("Consumed driver counter bid response from topic='{}', partition={}, offset={}, biddingId='{}', driverId='{}'",
            topic, partition, offset, response.getBiddingId(), response.getDriverId());

        try {
            biddingService.handleDriverCounterBidResponse(response);
            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged driver counter bid response for biddingId='{}'",
                response.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing driver counter bid response for biddingId='{}', driverId='{}'",
                response.getBiddingId(), response.getDriverId(), e);
            throw e;
        }
    }

    @KafkaListener(topics = "rider-driver-selected", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeRiderDriverSelection(
        @Payload RiderBidSelectionDTO selection,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment) {

        log.info("Consumed rider driver selection from topic='{}', partition={}, offset={}, biddingId='{}', riderId='{}', selectedDriverId='{}'",
            topic, partition, offset, selection.getBiddingId(), selection.getRiderId(), selection.getSelectedDriverId());

        try {
            biddingService.handleRiderDriverSelection(selection);
            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged rider driver selection for biddingId='{}'",
                selection.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing rider driver selection for biddingId='{}', riderId='{}', selectedDriverId='{}'",
                selection.getBiddingId(), selection.getRiderId(), selection.getSelectedDriverId(), e);
            throw e;
        }
    }

    @KafkaListener(topics = "bidding-cancelled", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeBiddingCancellation(
        @Payload BidCancellationDTO cancellation,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment) {

        log.info("Consumed bidding cancellation from topic='{}', partition={}, offset={}, biddingId='{}', cancelledBy='{}'",
            topic, partition, offset, cancellation.getBiddingId(), cancellation.getCancelledBy());

        try {
            biddingService.handleBiddingCancellation(cancellation);
            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged bidding cancellation for biddingId='{}'",
                cancellation.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing bidding cancellation for biddingId='{}', cancelledBy='{}'",
                cancellation.getBiddingId(), cancellation.getCancelledBy(), e);
            throw e;
        }
    }

    @KafkaListener(topics = "driver-location-updated", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeDriverLocationUpdate(
        @Payload DriverLocationUpdateDTO locationUpdate,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment) {

        log.info("Consumed driver location update from topic='{}', partition={}, offset={}, biddingId='{}', driverId='{}'",
            topic, partition, offset, locationUpdate.getBiddingId(), locationUpdate.getDriverId());

        try {
            biddingService.handleDriverLocationUpdate(locationUpdate);
            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged driver location update for biddingId='{}'",
                locationUpdate.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing driver location update for biddingId='{}', driverId='{}'",
                locationUpdate.getBiddingId(), locationUpdate.getDriverId(), e);
            throw e;
        }
    }

    @KafkaListener(topics = "rider-auto-accept-disabled", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeRiderAutoAcceptDisabled(
        @Payload RiderAutoAcceptDisabledDTO autoAcceptDisabled,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment) {

        log.info("Consumed rider auto-accept disabled from topic='{}', partition={}, offset={}, biddingId='{}', riderId='{}'",
            topic, partition, offset, autoAcceptDisabled.getBiddingId(), autoAcceptDisabled.getRiderId());

        try {
            biddingService.handleRiderAutoAcceptDisabled(autoAcceptDisabled);
            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged rider auto-accept disabled for biddingId='{}'",
                autoAcceptDisabled.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing rider auto-accept disabled for biddingId='{}', riderId='{}'",
                autoAcceptDisabled.getBiddingId(), autoAcceptDisabled.getRiderId(), e);
            throw e;
        }
    }

    @KafkaListener(topics = "driver-bid-withdrawn", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeDriverBidWithdrawal(
        @Payload DriverBidWithdrawalDTO withdrawal,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment) {

        log.info("Consumed driver bid withdrawal from topic='{}', partition={}, offset={}, biddingId='{}', driverId='{}'",
            topic, partition, offset, withdrawal.getBiddingId(), withdrawal.getDriverId());

        try {
            biddingService.handleDriverBidWithdrawal(withdrawal);
            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged driver bid withdrawal for biddingId='{}'",
                withdrawal.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing driver bid withdrawal for biddingId='{}', driverId='{}'",
                withdrawal.getBiddingId(), withdrawal.getDriverId(), e);
            throw e;
        }
    }

    @KafkaListener(topics = "rider-bid-timeout-extension", groupId = "bidding-service-group", containerFactory = "kafkaListenerContainerFactory")
    public void consumeRiderBidTimeoutExtension(
        @Payload RiderBidTimeoutExtensionDTO timeoutExtension,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset,
        Acknowledgment acknowledgment) {

        log.info("Consumed rider bid timeout extension from topic='{}', partition={}, offset={}, biddingId='{}', riderId='{}'",
            topic, partition, offset, timeoutExtension.getBiddingId(), timeoutExtension.getRiderId());

        try {
            biddingService.handleRiderBidTimeoutExtension(timeoutExtension);
            acknowledgment.acknowledge();
            log.debug("Successfully processed and acknowledged rider bid timeout extension for biddingId='{}'",
                timeoutExtension.getBiddingId());
        } catch (Exception e) {
            log.error("Error processing rider bid timeout extension for biddingId='{}', riderId='{}'",
                timeoutExtension.getBiddingId(), timeoutExtension.getRiderId(), e);
            throw e;
        }
    }
}
