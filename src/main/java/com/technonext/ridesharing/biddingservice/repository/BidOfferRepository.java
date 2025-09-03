package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface BidOfferRepository extends JpaRepository<BidOffer, String> {

    // Find all bids for a session
    List<BidOffer> findBySessionId(String sessionId);

    // Find bid by session and driver
    Optional<BidOffer> findBySessionIdAndDriverId(String sessionId, String driverId);

}