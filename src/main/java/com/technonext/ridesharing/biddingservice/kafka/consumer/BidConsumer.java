package com.technonext.ridesharing.biddingservice.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.ridesharing.biddingservice.constant.KafkaTopics;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.kafka.command.BidActionCommand;
import com.technonext.ridesharing.biddingservice.service.impl.BiddingServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Log4j2
public class BidConsumer {

    private final BiddingServiceImpl biddingService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaTopics.BID_ACTION)
    public void handleBidAction(@Payload String commandJson) throws JsonProcessingException {
        log.info("received info {}", commandJson);
        BidActionCommand command = objectMapper.readValue(commandJson, BidActionCommand.class);
        log.info("Received BID_ACTION command: {} for bid: {} by participant: {}",
                command.getRequest().getAction(), command.getBidId(), command.getParticipantId());

        try {
            biddingService.actOnBid(command.getBidId(), command.getParticipantId(), command.getRequest());
            log.info("Successfully processed bid action: {} for bid: {}",
                    command.getRequest().getAction(), command.getBidId());
        } catch (BiddingException e) {
            log.error("Failed to process bid action: {} for bid: {}",
                    command.getRequest().getAction(), command.getBidId(), e);
            // TODO: Publish error event to WebSocket Service
        }
    }
}