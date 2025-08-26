package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidOfferRepository extends JpaRepository<BidOffer, String> {
    List<BidOffer> findBySessionIdAndFromParticipantId(String sessionId, String participantId);
    List<BidOffer> findBySessionId(String sessionId);
}