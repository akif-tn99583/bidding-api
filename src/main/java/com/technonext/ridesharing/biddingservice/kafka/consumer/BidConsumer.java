package com.technonext.ridesharing.biddingservice.kafka.consumer;

import com.technonext.ridesharing.biddingservice.constant.KafkaTopics;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.kafka.command.BidActionCommand;
import com.technonext.ridesharing.biddingservice.service.Impl.BiddingCombinedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class BidConsumer {

    private final BiddingCombinedService biddingService;

    @KafkaListener(topics = KafkaTopics.BID_ACTION)
    public void handleBidAction(@Payload BidActionCommand command) {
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