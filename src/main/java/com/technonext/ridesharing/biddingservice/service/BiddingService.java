package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;

import java.util.List;

public interface BiddingService {

    // =============================
    // Active Bids
    // =============================

    /**
     * Fetch all active bids for a given participant.
     *
     * @param participantId the participant ID (driver or user)
     * @return list of active bids
     * @throws BiddingException if any error occurs while fetching bids
     */
    List<ActiveBidsResponse> getActiveBids(String participantId) throws BiddingException;

    // =============================
    // Create Bid
    // =============================

    /**
     * Create a new bid for a session.
     *
     * @param participantId the participant ID creating the bid
     * @param request       the bid request data
     * @return the created bid details
     * @throws BiddingException if creation fails
     */
    BidResponse createBid(String participantId, BidRequest request) throws BiddingException;

    // =============================
    // Act on Bid
    // =============================

    /**
     * Act on a bid by accepting, rejecting, or countering.
     *
     * @param bidId         the bid ID
     * @param participantId the participant ID performing the action
     * @param request       the bid action request
     * @return the updated bid details
     * @throws BiddingException if the action cannot be performed
     */
    BidResponse actOnBid(String bidId, String participantId, BidActionRequest request) throws BiddingException;
}
