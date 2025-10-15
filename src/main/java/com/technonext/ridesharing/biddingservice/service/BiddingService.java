package com.technonext.ridesharing.biddingservice.service;

import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;

import java.util.List;

/**
 * Service interface for managing bid operations.
 * Handles bid actions (accept, reject, counter) and retrieving active bids.
 */
public interface BiddingService {

    /**
     * Retrieves all active bids for a specific participant (driver)
     *
     * @param participantId the unique identifier of the participant
     * @return list of ActiveBidsResponse containing all active bidding sessions
     */
    List<ActiveBidsResponse> getActiveBids(String participantId);

    /**
     * Performs an action on a specific bid (accept, reject, or counter)
     *
     * @param bidId the unique identifier of the bid
     * @param participantId the ID of the participant performing the action
     * @param request the bid action request containing action type and optional counter amount
     * @return BidResponse with updated bid status and session completion status
     * @throws BiddingException if bid not found, participant unauthorized, or action invalid
     */
    BidResponse actOnBid(String bidId, String participantId, BidActionRequest request)
            throws BiddingException;
}