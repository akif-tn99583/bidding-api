package com.technonext.ridesharing.biddingservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publishes an event to Kafka asynchronously with default key (null)
     */
    public void publishEvent(String topic, Object message) {
        publishEvent(topic, null, message);
    }

    /**
     * Publishes an event to Kafka asynchronously with specified key
     */
    public void publishEvent(String topic, String key, Object message) {
        try {
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, message);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.debug("Successfully published message to topic '{}' with key '{}': partition={}, offset={}",
                        topic, key,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                } else {
                    log.error("Failed to publish message to topic '{}' with key '{}': {}",
                        topic, key, ex.getMessage(), ex);
                }
            });

        } catch (Exception e) {
            log.error("Error publishing message to topic '{}' with key '{}': {}",
                topic, key, e.getMessage(), e);
            throw new RuntimeException("Failed to publish message to Kafka", e);
        }
    }

    /**
     * Publishes an event to Kafka synchronously with specified key
     * Use this only when you need to ensure the message is sent before proceeding
     */
    public void publishEventSync(String topic, String key, Object message) {
        publishEventSync(topic, key, message, 10); // Default 10 second timeout
    }

    /**
     * Publishes an event to Kafka synchronously with specified key and timeout
     */
    public void publishEventSync(String topic, String key, Object message, int timeoutSeconds) {
        try {
            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topic, key, message);
            SendResult<String, Object> result = future.get(timeoutSeconds, TimeUnit.SECONDS);

            log.debug("Successfully published message synchronously to topic '{}' with key '{}': partition={}, offset={}",
                topic, key,
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset());

        } catch (Exception e) {
            log.error("Error publishing message synchronously to topic '{}' with key '{}': {}",
                topic, key, e.getMessage(), e);
            throw new RuntimeException("Failed to publish message to Kafka synchronously", e);
        }
    }

    /**
     * Publishes multiple events to the same topic in batch
     */
    public void publishEventsBatch(String topic, java.util.Map<String, Object> keyMessagePairs) {
        if (keyMessagePairs == null || keyMessagePairs.isEmpty()) {
            log.warn("Attempted to publish empty batch to topic: {}", topic);
            return;
        }

        try {
            java.util.List<CompletableFuture<SendResult<String, Object>>> futures =
                new java.util.ArrayList<>();

            for (java.util.Map.Entry<String, Object> entry : keyMessagePairs.entrySet()) {
                CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(topic, entry.getKey(), entry.getValue());
                futures.add(future);
            }

            // Wait for all to complete
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0]));

            allFutures.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Successfully published batch of {} messages to topic '{}'",
                        keyMessagePairs.size(), topic);
                } else {
                    log.error("Failed to publish batch to topic '{}': {}", topic, ex.getMessage(), ex);
                }
            });

        } catch (Exception e) {
            log.error("Error publishing batch to topic '{}': {}", topic, e.getMessage(), e);
            throw new RuntimeException("Failed to publish batch to Kafka", e);
        }
    }

    /**
     * Publishes an event with retry capability
     */
    public void publishEventWithRetry(String topic, String key, Object message, int maxRetries) {
        int attempt = 0;
        Exception lastException = null;

        while (attempt < maxRetries) {
            try {
                publishEventSync(topic, key, message, 5); // 5 second timeout per attempt
                log.debug("Successfully published message to topic '{}' on attempt {}", topic, attempt + 1);
                return;

            } catch (Exception e) {
                lastException = e;
                attempt++;

                if (attempt < maxRetries) {
                    log.warn("Failed to publish message to topic '{}' on attempt {}, retrying...",
                        topic, attempt);

                    try {
                        Thread.sleep(1000 * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Publishing interrupted", ie);
                    }
                }
            }
        }

        log.error("Failed to publish message to topic '{}' after {} attempts", topic, maxRetries);
        throw new RuntimeException("Failed to publish after " + maxRetries + " attempts", lastException);
    }

    /**
     * Checks if Kafka is available by attempting to send metadata request
     */
    public boolean isKafkaAvailable() {
        try {
            // Try to get metadata for a test topic - this will fail if Kafka is down
            kafkaTemplate.partitionsFor("__test__");
            return true;
        } catch (Exception e) {
            log.debug("Kafka availability check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Flushes any pending messages to Kafka
     */
    public void flush() {
        try {
            kafkaTemplate.flush();
            log.debug("Flushed pending Kafka messages");
        } catch (Exception e) {
            log.error("Error flushing Kafka messages: {}", e.getMessage(), e);
        }
    }
}