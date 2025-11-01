package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface BidOfferRepository extends JpaRepository<BidOffer, String> {

    Optional<BidOffer> findByBiddingSession_SessionIdAndDriverId(String sessionId, String driverId);
    @Query("SELECT bo FROM BidOffer bo " +
            "WHERE bo.biddingSession.sessionId = :sessionId " +
            "AND bo.userStatus <> 'REJECT'")
    List<BidOffer> findByBiddingSession_SessionId(@Param("sessionId") String sessionId);
}
