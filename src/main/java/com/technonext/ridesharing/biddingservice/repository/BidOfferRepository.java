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
}
