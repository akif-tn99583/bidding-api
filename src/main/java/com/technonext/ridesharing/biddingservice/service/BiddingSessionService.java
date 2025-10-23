package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.CancelBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.ExtendBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.CancelBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ExtendBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;

import java.util.List;

/**
 * Service interface for managing bidding sessions.
 * Handles session lifecycle operations including creation, cancellation, extension, and driver management.
 */
public interface BiddingSessionService {

    /**
     * Creates a new bidding session with specified configuration and participants
     *
     * @param request the bidding session creation request containing trip details, drivers, and configuration
     * @return BiddingSessionResponse with created session details
     * @throws BiddingException if session creation fails due to validation or system errors
     */
    BiddingSessionResponse createBiddingSession(BiddingSessionRequest request) throws BiddingException;

    /**
     * Retrieves detailed information about a specific bidding session
     *
     * @param sessionId the unique identifier of the bidding session
     * @param participantId the ID of the participant requesting session details
     * @return BiddingSessionDetailsResponse containing session and bid information
     * @throws BiddingException if session not found or participant lacks access
     */
    BiddingSessionDetailsResponse getBiddingSessionDetails(String sessionId, String participantId)
            throws BiddingException;

    /**
     * Cancels an active bidding session
     *
     * @param sessionId the unique identifier of the session to cancel
     * @param request the cancellation request containing reason
     * @return CancelBiddingSessionResponse with cancellation confirmation
     * @throws BiddingException if session cannot be cancelled (e.g., already completed)
     */
    CancelBiddingSessionResponse cancelBiddingSession(String sessionId, CancelBiddingSessionRequest request)
            throws BiddingException;

    /**
     * Extends the timeout duration of an active bidding session
     *
     * @param sessionId the unique identifier of the session to extend
     * @param request the extension request containing additional minutes
     * @return ExtendBiddingSessionResponse with updated timeout information
     * @throws BiddingException if session cannot be extended or validation fails
     */
    ExtendBiddingSessionResponse extendBiddingSession(String sessionId, ExtendBiddingSessionRequest request)
            throws BiddingException;

    /**
     * Adds new drivers to an existing bidding session
     *
     * @param sessionId the unique identifier of the session
     * @param drivers list of driver details to add
     * @throws BiddingException if session is not active or driver addition fails
     */
    void addDriversToSession(String sessionId, List<BiddingSessionRequest.Driver> drivers)
            throws BiddingException;

    /**
     * Marks a bidding session as ended
     *
     * @param sessionId the unique identifier of the session to end
     * @throws BiddingException if session not found or already ended
     */
    void endSession(String sessionId) throws BiddingException;

    /**
     * Finds a bidding session by its unique identifier
     *
     * @param sessionId the unique identifier of the session
     * @return BiddingSession entity
     * @throws BiddingException if session not found
     */
    BiddingSession findSessionById(String sessionId) throws BiddingException;
}