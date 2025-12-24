package com.technonext.ridesharing.biddingservice.model.mapper;

import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.repository.BidOfferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class BidMapper {

    private final LocationMapper locationMapper;
    private final BidOfferRepository bidOfferRepository;

    public List<BidOffer> buildInitialBidOffers(BiddingSession session, BiddingSessionRequest request, String passengerId) {
        return request.getDrivers().stream()
                .map(driver -> BidOffer.builder()
                        .bidId(UUID.randomUUID().toString())
                        .biddingSession(session)  // ✅ set the entity, not the ID
                        .userId(passengerId)
                        .driverId(driver.getParticipantId())
                        .amount(session.getInitialFare())
                        .userStatus(BidStatus.PENDING)
                        .driverStatus(BidStatus.PENDING)
                        .distanceToPickUp(driver.getDriverDistanceToPickUp())
                        .timeToPickUp(driver.getDriverTimeToPickUp())
                        .pickUpToDropOffDistance(driver.getPickUpToDropOffDistance())
                        .pickUpToDropOffTime(driver.getPickUpToDropOffTime())
                        .build())
                .collect(Collectors.toList());
    }


    public BidResponse buildBidResponse(BidOffer bidOffer,
                                        String participantId,
                                        boolean sessionCompleted,
                                        boolean autoAcceptTriggered) {
        boolean isUser = bidOffer.getUserId().equals(participantId);

        return BidResponse.builder()
                .bidId(bidOffer.getBidId())
                .sessionId(bidOffer.getBiddingSession().getSessionId())
                .fromParticipantId(participantId)
                .toParticipantId(isUser ? bidOffer.getDriverId() : bidOffer.getUserId())
                .amount(bidOffer.getAmount())
                .message(bidOffer.getMessage())
                .status(isUser ? bidOffer.getUserStatus().name() : bidOffer.getDriverStatus().name())
                .autoAcceptTriggered(autoAcceptTriggered)
                .autoAcceptMessage(sessionCompleted ? "Session completed - both parties accepted" : null)
                .build();
    }

    public ActiveBidsResponse buildActiveBidsResponse(List<BiddingSession> activeSessions, String driverId) {
        List<ActiveBidsResponse.ActiveSession> activeSessionDtos = activeSessions.stream()
                .map(session -> buildActiveSessionForDriver(session, driverId))
                .collect(Collectors.toList());

        return ActiveBidsResponse.builder()
                .activeSessions(activeSessionDtos)
                .build();
    }

    public ActiveBidsResponse.ActiveSession buildActiveSessionForDriver(BiddingSession session, String driverId) {
        // Find current bid for this driver
        ActiveBidsResponse.CurrentBid currentBid = bidOfferRepository.findByBiddingSession_SessionIdAndDriverId(session.getSessionId(), driverId)
                .map(this::buildCurrentBid)
                .orElse(null);

        return ActiveBidsResponse.ActiveSession.builder()
                .sessionId(session.getSessionId())
                .tripId(session.getTripDetails().getTripId())
                .sessionTimeoutAt(convertToInstant(session.getSessionTimeoutAt()))
                .initialFare(session.getInitialFare())
                .maxFare(BigDecimal.valueOf(session.getTripDetails().getFare().getMaxFare()))
                .minFare(BigDecimal.valueOf(session.getTripDetails().getFare().getMinFare()))
                .increaseSteps(session.getTripDetails().getFare().getIncreaseSteps())
                .decreaseSteps(session.getTripDetails().getFare().getDecreaseSteps())
                .currency(session.getTripDetails().getFare().getCurrency())
                .pickup(locationMapper.mapToActiveBidsLocation(session.getTripDetails().getPickup()))
                .destination(locationMapper.mapToActiveBidsLocation(session.getTripDetails().getDestination()))
                .stoppages(locationMapper.mapToActiveBidsLocations(session.getTripDetails().getStoppages()))
                .user(buildActiveBidsUser(session.getTripDetails().getUserDetails()))
                .currentBid(currentBid)
                .autoAcceptEnabled(session.isAutoAcceptEnabled())
                .autoAcceptPrice(session.getAutoAcceptPrice())
                .build();
    }

    public ActiveBidsResponse.CurrentBid buildCurrentBid(BidOffer bid) {
        return ActiveBidsResponse.CurrentBid.builder()
                .bidId(bid.getBidId())
                .amount(bid.getAmount())
                .message(bid.getMessage())
                .status(bid.getUserStatus().name())

                .distanceToPickUp(bid.getPickUpToDropOffDistance())
                .timeToPickUp(bid.getTimeToPickUp())
                .pickUpToDropOffDistance(bid.getPickUpToDropOffDistance())
                .pickUpToDropOffTime(bid.getPickUpToDropOffTime())
                .build();
    }

    private ActiveBidsResponse.User buildActiveBidsUser(com.technonext.ridesharing.biddingservice.model.entity.SessionParticipant userDetails) {
        return ActiveBidsResponse.User.builder()
                .participantId(userDetails.getParticipantId())
                .fullName(userDetails.getFullName())
                .rating(userDetails.getRating())
                .mobileNumber(userDetails.getMobileNumber())
                .profilePicturePath(userDetails.getProfilePicturePath())
                .build();
    }

    private Instant convertToInstant(LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.atZone(ZoneId.systemDefault()).toInstant() : null;
    }
}