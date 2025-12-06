package com.technonext.ridesharing.biddingservice.kafka.producer;

import com.technonext.ridesharing.biddingservice.constant.KafkaTopics;
import com.technonext.ridesharing.biddingservice.model.kafka.event.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Log4j2
public class TripFinderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishSessionCreated(SessionCreatedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event);
        log.debug("Published SessionCreated event");
    }

    public void publishSessionCancelled(SessionCancelledEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event);
        log.debug("Published SessionCancelled event");
    }

    public void publishSessionExtended(SessionExtendedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event);
        log.debug("Published SessionExtended event");
    }

    public void publishDriversAdded(DriversAddedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event);
        log.debug("Published DriversAdded event");
    }

    public void publishDriversRemoved(DriversRemovedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event);
        log.debug("Published DriversRemoved event for session: {}", event.getSessionId());
    }

    public void publishSessionCompleted(SessionCompletedEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event);
        log.debug("Published SessionCompleted event");
    }

    public void publishSessionTimeout(SessionTimeoutEvent event) {
        sendMessage(KafkaTopics.BIDDING_SESSION_EVENTS, event);
        log.debug("Published SessionTimeout event");
    }

    public void publishBidActivity(TripFinderNotifyEvent event) {
        sendMessage(KafkaTopics.BIDDING_BID_EVENTS, event);
//        log.debug("Published BidActivity event for bid: {}", event.getResponse().getBidId());
    }

    public void publishError(ErrorEvent event) {
        sendMessage(KafkaTopics.BIDDING_ERROR_EVENTS, event);
        log.debug("Published Error event: {}", event.getErrorType());
    }

    private void sendMessage(String topic, Object payload) {
        try {
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, payload);
            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.warn("Failed to send message to topic: {}", topic, ex);
                }
            });
        } catch (Exception e) {
            log.warn("Error sending message to topic: {}", topic, e);
        }
    }
}
