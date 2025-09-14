package com.technonext.ridesharing.biddingservice.kafka.producer;

import com.technonext.ridesharing.biddingservice.constant.KafkaTopics;
import com.technonext.ridesharing.biddingservice.model.kafka.event.BidNotificationEvent;
import com.technonext.ridesharing.biddingservice.model.kafka.event.ErrorNotificationEvent;
import com.technonext.ridesharing.biddingservice.model.kafka.event.SessionNotificationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Log4j2
public class WebSocketEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishSessionNotification(SessionNotificationEvent event) {
        sendMessage(KafkaTopics.WEBSOCKET_SESSION_EVENTS, event);
        log.debug("Published SessionNotification event to recipient: {}", event.getRecipient());
    }

    public void publishBidNotification(BidNotificationEvent event) {
        sendMessage(KafkaTopics.WEBSOCKET_BID_EVENTS, event);
        log.debug("Published BidNotification event to recipient: {}", event.getRecipient());
    }

    public void publishErrorNotification(ErrorNotificationEvent event) {
        sendMessage(KafkaTopics.WEBSOCKET_ERROR_EVENTS, event);
        log.debug("Published ErrorNotification event to recipient: {}", event.getRecipient());
    }

    private void sendMessage(String topic, Object payload) {
        try {
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, payload);
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.debug("Message sent to topic: {}", topic);
                } else {
                    log.error("Failed to send message to topic: {}", topic, ex);
                }
            });
        } catch (Exception e) {
            log.error("Error sending message to topic: {}", topic, e);
        }
    }
}
