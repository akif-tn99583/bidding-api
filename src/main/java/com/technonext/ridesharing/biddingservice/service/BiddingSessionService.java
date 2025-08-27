package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.CancelBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.ExtendBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.CancelBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ExtendBiddingSessionResponse;

import java.util.List;

/**
 * Service interface for managing bidding sessions.
 * <p>
 * Provides methods to create, fetch, cancel, and extend bidding sessions.
 */
public interface BiddingSessionService {

    /**
     * Creates a new bidding session.
     *
     * @param request the session creation request
     * @return the created session response
     * @throws BiddingException if session creation fails
     */
    BiddingSessionResponse createBiddingSession(BiddingSessionRequest request) throws BiddingException;

    /**
     * Retrieves bidding session details based on sessionId and participantId.
     *
     * @param sessionId     the session identifier
     * @param participantId the participant identifier (user or driver)
     * @return session details response
     * @throws BiddingException if fetching fails or access is invalid
     */
    BiddingSessionDetailsResponse getBiddingSessionDetails(String sessionId, String participantId) throws BiddingException;

    /**
     * Cancels an active bidding session.
     *
     * @param sessionId the session identifier
     * @param request   the cancellation request with reason
     * @return cancellation response containing status and timestamp
     * @throws BiddingException if cancellation fails or session is not active
     */
    CancelBiddingSessionResponse cancelBiddingSession(String sessionId, CancelBiddingSessionRequest request) throws BiddingException;

    /**
     * Extends the timeout of an active bidding session.
     *
     * @param sessionId the session identifier
     * @param request   the extend request with additional minutes
     * @return extend response containing old and new timeout details
     * @throws BiddingException if session cannot be extended
     */
    ExtendBiddingSessionResponse extendBiddingSession(String sessionId, ExtendBiddingSessionRequest request) throws BiddingException;


    void addDriversToSession(String sessionId, List<BiddingSessionRequest.Driver> drivers) throws BiddingException;
}
