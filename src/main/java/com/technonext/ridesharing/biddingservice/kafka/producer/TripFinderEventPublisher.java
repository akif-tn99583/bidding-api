package com.technonext.ridesharing.biddingservice.kafka.producer;

import com.technonext.ridesharing.biddingservice.constant.KafkaTopics;
import com.technonext.ridesharing.biddingservice.model.kafka.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripFinderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishSessionCreated(SessionCreatedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event.getSessionId(), event);
        log.debug("Published SessionCreated event for session: {}", event.getSessionId());
    }

    public void publishSessionCancelled(SessionCancelledEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event.getSessionId(), event);
        log.debug("Published SessionCancelled event for session: {}", event.getSessionId());
    }

    public void publishSessionExtended(SessionExtendedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event.getSessionId(), event);
        log.debug("Published SessionExtended event for session: {}", event.getSessionId());
    }

    public void publishDriversAdded(DriversAddedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event.getSessionId(), event);
        log.debug("Published DriversAdded event for session: {}", event.getSessionId());
    }

    public void publishSessionCompleted(SessionCompletedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event.getSessionId(), event);
        log.debug("Published SessionCompleted event for session: {}", event.getSessionId());
    }

    public void publishSessionTimeout(SessionTimeoutEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event.getSessionId(), event);
        log.debug("Published SessionTimeout event for session: {}", event.getSessionId());
    }

    public void publishBidActivity(BidActivityEvent event) {
        sendMessage(KafkaTopics.BIDDING_BID_EVENTS, event.getSessionId(), event);
        log.debug("Published BidActivity event for session: {} bid: {}", event.getSessionId(), event.getResponse().getBidId());
    }

    public void publishError(ErrorEvent event) {
        sendMessage(KafkaTopics.BIDDING_ERROR_EVENTS, event.getSessionId(), event);
        log.debug("Published Error event for session: {} error: {}", event.getSessionId(), event.getErrorType());
    }

    private void sendMessage(String topic, String key, Object payload) {
        try {
            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(topic, key, payload);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.debug("Successfully sent message to topic: {} with key: {}", topic, key);
                } else {
                    log.error("Failed to send message to topic: {} with key: {}", topic, key, ex);
                }
            });
        } catch (Exception e) {
            log.error("Error sending message to topic: {}", topic, e);
        }
    }
}