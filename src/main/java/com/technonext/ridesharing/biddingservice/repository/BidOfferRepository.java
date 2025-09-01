package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BidOfferRepository extends JpaRepository<BidOffer, String> {

    // Find all bids for a session using the session object
    List<BidOffer> findBySession(BiddingSession session);

    // Find bid by session and driver using the session object
    Optional<BidOffer> findBySessionAndDriverId(BiddingSession session, String driverId);
}