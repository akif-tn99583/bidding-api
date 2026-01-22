package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BidOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Repository
public interface BidOfferRepository extends JpaRepository<BidOffer, String> {

//    Optional<BidOffer> findByBiddingSession_SessionIdAndDriverId(String sessionId, String driverId);


    // ========== DRIVER PERSPECTIVE (Timeout-Aware) ==========

    @Query("SELECT b FROM BidOffer b " +
            "WHERE b.biddingSession.sessionId = :sessionId " +
            "AND b.driverId = :driverId " +
            "AND b.lifecycleStatus = 'ACTIVE' " +
            "AND (b.driverTimeoutAt IS NULL OR b.driverTimeoutAt > :currentTime)")
    Optional<BidOffer> findActiveDriverBid(
            @Param("sessionId") String sessionId,
            @Param("driverId") String driverId,
            @Param("currentTime") LocalDateTime currentTime
    );

    @Query("SELECT b FROM BidOffer b " +
            "WHERE b.driverId = :driverId " +
            "AND b.biddingSession.sessionId != :excludeSessionId " +
            "AND b.lifecycleStatus = :lifecycleStatus " +
            "AND (b.driverTimeoutAt IS NULL OR b.driverTimeoutAt > :currentTime)")
    List<BidOffer> findDriverActiveBidsInOtherSessions(
            @Param("driverId") String driverId,
            @Param("excludeSessionId") String excludeSessionId,
            @Param("lifecycleStatus") String lifecycleStatus,
            @Param("currentTime") LocalDateTime currentTime
    );

    // ========== USER/SESSION PERSPECTIVE (Timeout-Aware) ==========

    @Query("SELECT b FROM BidOffer b " +
            "WHERE b.biddingSession.sessionId = :sessionId " +
            "AND b.lifecycleStatus != :excludeStatus " +
            "AND (b.userTimeoutAt IS NULL OR b.userTimeoutAt > :currentTime) " +
            "AND (b.driverTimeoutAt IS NULL OR b.driverTimeoutAt > :currentTime)")
    List<BidOffer> findActiveSessionBids(
            @Param("sessionId") String sessionId,
            @Param("excludeStatus") String excludeStatus,
            @Param("currentTime") LocalDateTime currentTime
    );
//
//    // NEW: Find driver's bids in other sessions with specific lifecycle status
//    List<BidOffer> findByDriverIdAndBiddingSession_SessionIdNotAndLifecycleStatus(
//            String driverId, String excludeSessionId, String lifecycleStatus);
//
//    // NEW: Find bids for a session excluding specific lifecycle status
//    List<BidOffer> findByBiddingSession_SessionIdAndLifecycleStatusNot(
//            String sessionId, String excludeLifecycleStatus);
}