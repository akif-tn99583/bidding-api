package com.technonext.ridesharing.biddingservice.service.validation;

import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.enums.SessionStatus;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingStatusDictionary;
import com.technonext.ridesharing.biddingservice.service.util.DateTimeService;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Log4j2
public class ValidationService {

    public void validateBiddingSessionRequest(BiddingSessionRequest request) throws BiddingException {
        validateTripDetails(request.getTripDetails());
        validateUserDetails(request.getUser());
        validateDriverList(request.getDrivers());
        validateFareDetails(request.getFare());
        validateBiddingConfig(request.getBiddingConfig());
        validateLocations(request.getPickup(), request.getDestination());
    }

    public void validateUserHasNoActiveSessions(String passengerId, long activeSessionCount)
            throws BiddingException {
        if (activeSessionCount > 0) {
            log.warn("User {} attempted to create session while having {} active sessions",
                    passengerId, activeSessionCount);
            throw new BiddingException(
                    "You already have an active bidding session. Please complete or cancel it before creating a new one.",
                    BiddingSessionStatusDictionary.USER_HAS_ACTIVE_SESSION.getStatusCode()
            );
        }
    }

    public void validateSessionIsActive(BiddingSession session, String operation) throws BiddingException {
        if (session.getStatus() != SessionStatus.ACTIVE) {
            log.warn("Attempted to {} on inactive session: {} with status: {}",
                    operation, session.getSessionId(), session.getStatus());
            throw new BiddingException(
                    String.format("Cannot %s session that is %s", operation, session.getStatus()),
                    BiddingSessionStatusDictionary.SESSION_ALREADY_ENDED.getStatusCode()
            );
        }

        if (DateTimeService.hasSessionTimedOut(session.getSessionTimeoutAt())) {
            log.warn("Attempted to {} on expired session: {} (timeout: {})",
                    operation, session.getSessionId(), session.getSessionTimeoutAt());
            throw new BiddingException(
                    String.format("Cannot %s session that has timed out", operation),
                    BiddingSessionStatusDictionary.SESSION_EXPIRED.getStatusCode()
            );
        }
    }

    public void validateBidIsActive(BidOffer bidOffer) throws BiddingException {
        if (!"ACTIVE".equals(bidOffer.getLifecycleStatus())) {
            log.warn("Attempted to act on inactive bid: {} with lifecycle status: {}",
                    bidOffer.getBidId(), bidOffer.getLifecycleStatus());
            throw new BiddingException(
                    "This bid is no longer available. The driver may have been matched with another passenger.",
                    BiddingStatusDictionary.BID_NOT_AVAILABLE.getStatusCode()
            );
        }
    }

    public void validateBidTimeout(BidOffer bidOffer, ParticipantRole participantRole) throws BiddingException {
        LocalDateTime currentTime = DateTimeService.getCurrentDateTime();
        LocalDateTime relevantTimeout = participantRole == ParticipantRole.DRIVER
                ? bidOffer.getDriverTimeoutAt()
                : bidOffer.getUserTimeoutAt();

        if (relevantTimeout != null && currentTime.isAfter(relevantTimeout)) {
            String participantType = participantRole == ParticipantRole.DRIVER ? "driver" : "user";
            log.warn("Attempted to act on expired bid: {} by {} (timeout: {})",
                    bidOffer.getBidId(), participantType, relevantTimeout);
            throw new BiddingException(
                    "This bid has expired. The time to respond has passed.",
                    BiddingStatusDictionary.BID_NOT_AVAILABLE.getStatusCode()
            );
        }
    }

    public ParticipantRole validateParticipantAuthorization(BidOffer bidOffer, String participantId, String operation) throws BiddingException {
        boolean isUser = bidOffer.getUserId().equals(participantId);
        boolean isDriver = bidOffer.getDriverId().equals(participantId);

        if (!isUser && !isDriver) {
            log.warn("Unauthorized attempt to {} bid {} by participant {}", operation, bidOffer.getBidId(), participantId);
            throw new BiddingException(
                    String.format("Participant not authorized to %s this bid", operation),
                    BiddingStatusDictionary.BID_ACTION_NOT_ALLOWED.getStatusCode()
            );
        }

        // Determine participant type
        if (bidOffer.getUserId().equals(participantId)) {
            return ParticipantRole.USER;
        } else {
            return ParticipantRole.DRIVER;
        }
    }

    public void validatePassengerAccess(BiddingSession session, String participantId) throws BiddingException {
        if (!session.getPassengerId().equals(participantId)) {
            log.warn("Non-passenger {} attempted to access session details for session: {}", participantId, session.getSessionId());
            throw new BiddingException(
                    "Only passengers can view session details",
                    BiddingSessionStatusDictionary.SESSION_NOT_FOUND.getStatusCode()
            );
        }
    }

    public void validateCounterBidRequest(BigDecimal counterAmount) throws BiddingException {
        if (counterAmount == null || counterAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BiddingException(
                    "Counter bid amount must be greater than zero",
                    BiddingStatusDictionary.BID_ACTION_NOT_ALLOWED.getStatusCode()
            );
        }
    }

    public void validateExtensionRequest(int additionalMinutes) throws BiddingException {
        if (additionalMinutes <= 0) {
            throw new BiddingException(
                    "Additional minutes must be greater than zero",
                    BiddingSessionStatusDictionary.SESSION_ALREADY_ENDED.getStatusCode()
            );
        }

        if (additionalMinutes > 60) {
            throw new BiddingException(
                    "Cannot extend session by more than 60 minutes at once",
                    BiddingSessionStatusDictionary.SESSION_ALREADY_ENDED.getStatusCode()
            );
        }
    }

    private void validateTripDetails(BiddingSessionRequest.TripDetails tripDetails) throws BiddingException {
        if (tripDetails == null) {
            throw new BiddingException("Trip details cannot be null", HttpStatus.BAD_REQUEST.name());
        }

        if (isBlank(tripDetails.getTripId())) {
            throw new BiddingException("Trip ID cannot be empty", HttpStatus.BAD_REQUEST.name());
        }
    }

    private void validateUserDetails(BiddingSessionRequest.User user) throws BiddingException {
        if (user == null) {
            throw new BiddingException("User details cannot be null", HttpStatus.BAD_REQUEST.name());
        }

        if (isBlank(user.getParticipantId())) {
            throw new BiddingException("User participant ID cannot be empty", HttpStatus.BAD_REQUEST.name());
        }

        if (user.getUserPreference() == null) {
            throw new BiddingException("User preferences cannot be null", HttpStatus.BAD_REQUEST.name());
        }
    }

    private void validateDriverList(List<BiddingSessionRequest.Driver> drivers) throws BiddingException {
        if (!drivers.isEmpty()) {
            for (BiddingSessionRequest.Driver driver : drivers) {
                if (isBlank(driver.getParticipantId())) {
                    throw new BiddingException("Driver participant ID cannot be empty", HttpStatus.BAD_REQUEST.name());
                }
            }
        }
    }

    private void validateFareDetails(BiddingSessionRequest.Fare fare) throws BiddingException {
        if (fare == null) {
            throw new BiddingException("Fare details cannot be null", HttpStatus.BAD_REQUEST.name());
        }

        if (fare.getSuggestedFare() == null || fare.getSuggestedFare().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BiddingException("Suggested fare must be greater than zero", HttpStatus.BAD_REQUEST.name());
        }

        if (fare.getMinFare() != null && fare.getMaxFare() != null) {
            if (fare.getMinFare().compareTo(fare.getMaxFare()) > 0) {
                throw new BiddingException("Minimum fare cannot be greater than maximum fare", HttpStatus.BAD_REQUEST.name());
            }
        }
    }

    private void validateBiddingConfig(BiddingSessionRequest.BiddingConfig config) throws BiddingException {
        if (config == null) {
            throw new BiddingException("Bidding configuration cannot be null", HttpStatus.BAD_REQUEST.name());
        }

        if (config.getSessionTimeoutMinutes() <= 0) {
            throw new BiddingException("Session timeout must be greater than zero", HttpStatus.BAD_REQUEST.name());
        }

        if (config.getMaxCounterBids() < 0) {
            throw new BiddingException("Max counter bids cannot be negative", HttpStatus.BAD_REQUEST.name());
        }
    }

    private void validateLocations(BiddingSessionRequest.Location pickup, BiddingSessionRequest.Location destination) throws BiddingException {
        if (pickup == null) {
            throw new BiddingException("Pickup location cannot be null", HttpStatus.BAD_REQUEST.name());
        }

        if (destination == null) {
            throw new BiddingException("Destination location cannot be null", HttpStatus.BAD_REQUEST.name());
        }

        validateLocationCoordinates(pickup, "Pickup");
        validateLocationCoordinates(destination, "Destination");
    }

    private void validateLocationCoordinates(BiddingSessionRequest.Location location, String locationType) throws BiddingException {
        if (location.getLatitude() == null || location.getLongitude() == null) {
            throw new BiddingException(locationType + " coordinates cannot be null", HttpStatus.BAD_REQUEST.name());
        }

        double lat = location.getLatitude();
        double lng = location.getLongitude();

        if (lat < -90 || lat > 90) {
            throw new BiddingException(locationType + " latitude must be between -90 and 90", HttpStatus.BAD_REQUEST.name());
        }

        if (lng < -180 || lng > 180) {
            throw new BiddingException(locationType + " longitude must be between -180 and 180", HttpStatus.BAD_REQUEST.name());
        }
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}