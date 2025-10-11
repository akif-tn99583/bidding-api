package com.technonext.ridesharing.biddingservice.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technonext.ridesharing.biddingservice.constant.KafkaTopics;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.kafka.command.*;
import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import com.technonext.ridesharing.biddingservice.service.impl.BiddingServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Log4j2
public class SessionConsumer {

    private final BiddingSessionService biddingSessionService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaTopics.SESSION_CREATE)
    public void handleSessionCreate(@Payload String commandJson) throws JsonProcessingException {
        CreateSessionCommand command = objectMapper.readValue(commandJson, CreateSessionCommand.class);
        log.info("Received SESSION_CREATE command for trip: {}",
                command.getRequest().getTripDetails().getTripId());

        try {
            biddingSessionService.createBiddingSession(command.getRequest());
            log.info("Successfully created session for trip: {}",
                    command.getRequest().getTripDetails().getTripId());
        } catch (BiddingException e) {
            log.error("Failed to create session for trip: {}",
                    command.getRequest().getTripDetails().getTripId(), e);
            // TODO: Publish error event to Trip Finder
        }
    }

    @KafkaListener(topics = KafkaTopics.SESSION_CANCEL)
    public void handleSessionCancel(@Payload String commandJson) throws JsonProcessingException {
        CancelSessionCommand command = objectMapper.readValue(commandJson, CancelSessionCommand.class);
        log.info("Received SESSION_CANCEL command for session: {} with reason: {}",
                command.getSessionId(), command.getRequest().getCancellationReason());

        try {
            biddingSessionService.cancelBiddingSession(command.getSessionId(), command.getRequest());
            log.info("Successfully cancelled session: {}", command.getSessionId());
        } catch (BiddingException e) {
            log.error("Failed to cancel session: {}", command.getSessionId(), e);
            // TODO: Publish error event to Trip Finder
        }
    }

    @KafkaListener(topics = KafkaTopics.SESSION_EXTEND)
    public void handleSessionExtend(@Payload String commandJson) throws JsonProcessingException {
        ExtendSessionCommand command = objectMapper.readValue(commandJson, ExtendSessionCommand.class);
        log.info("Received SESSION_EXTEND command for session: {} by {} minutes",
                command.getSessionId(), command.getRequest().getAdditionalMinutes());

        try {
            biddingSessionService.extendBiddingSession(command.getSessionId(), command.getRequest());
            log.info("Successfully extended session: {}", command.getSessionId());
        } catch (BiddingException e) {
            log.error("Failed to extend session: {}", command.getSessionId(), e);
            // TODO: Publish error event to Trip Finder
        }
    }

    @KafkaListener(topics = KafkaTopics.SESSION_ADD_DRIVERS)
    public void handleSessionAddDrivers(@Payload String commandJson) throws JsonProcessingException {
        AddDriversCommand command = objectMapper.readValue(commandJson, AddDriversCommand.class);
        log.info("Received SESSION_ADD_DRIVERS command for session: {} with {} drivers",
                command.getSessionId(), command.getDrivers().size());

        try {
            biddingSessionService.addDriversToSession(command.getSessionId(), command.getDrivers());
            log.info("Successfully added drivers to session: {}", command.getSessionId());
        } catch (BiddingException e) {
            log.error("Failed to add drivers to session: {}", command.getSessionId(), e);
            // TODO: Publish error event to Trip Finder
        }
    }

    @KafkaListener(topics = KafkaTopics.SESSION_END)
    public void handleSessionEnd(@Payload String commandJson) throws JsonProcessingException {
        EndSessionCommand command = objectMapper.readValue(commandJson, EndSessionCommand.class);
        log.info("Received SESSION_END command for session: {}", command.getSessionId());

        try {
            biddingSessionService.endSession(command.getSessionId());
            log.info("Successfully ended session: {}", command.getSessionId());
        } catch (BiddingException e) {
            log.error("Failed to end session: {}", command.getSessionId(), e);
            // TODO: Publish error event to Trip Finder
        }
    }

}