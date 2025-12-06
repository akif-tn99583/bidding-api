package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface BidOfferRepository extends JpaRepository<BidOffer, String> {

    Optional<BidOffer> findByBiddingSession_SessionIdAndDriverId(String sessionId, String driverId);

    List<BidOffer> findByBiddingSession_SessionId(String sessionId);

    // NEW: Find driver's bids in other sessions with specific lifecycle status
    List<BidOffer> findByDriverIdAndBiddingSession_SessionIdNotAndLifecycleStatus(
            String driverId, String excludeSessionId, String lifecycleStatus);

    // NEW: Find bids for a session excluding specific lifecycle status
    List<BidOffer> findByBiddingSession_SessionIdAndLifecycleStatusNot(
            String sessionId, String excludeLifecycleStatus);
}