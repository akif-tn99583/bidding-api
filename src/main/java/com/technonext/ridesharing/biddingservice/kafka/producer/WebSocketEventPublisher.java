package com.technonext.ridesharing.biddingservice.kafka.producer;

import com.technonext.ridesharing.biddingservice.constant.KafkaTopics;
import com.technonext.ridesharing.biddingservice.model.kafka.event.BidNotificationEvent;
import com.technonext.ridesharing.biddingservice.model.kafka.event.ErrorNotificationEvent;
import com.technonext.ridesharing.biddingservice.model.kafka.event.SessionNotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishSessionNotification(SessionNotificationEvent event) {
        sendMessage(KafkaTopics.WEBSOCKET_SESSION_EVENTS, event.getSessionId(), event);
        log.debug("Published SessionNotification event for session: {} to recipient: {}",
                event.getSessionId(), event.getRecipient());
    }

    public void publishBidNotification(BidNotificationEvent event) {
        sendMessage(KafkaTopics.WEBSOCKET_BID_EVENTS, event.getSessionId(), event);
        log.debug("Published BidNotification event for session: {} to recipient: {}",
                event.getSessionId(), event.getRecipient());
    }

    public void publishErrorNotification(ErrorNotificationEvent event) {
        sendMessage(KafkaTopics.WEBSOCKET_ERROR_EVENTS, event.getSessionId(), event);
        log.debug("Published ErrorNotification event for session: {} to recipient: {}",
                event.getSessionId(), event.getRecipient());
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