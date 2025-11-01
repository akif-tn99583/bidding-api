package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BiddingSessionRepository extends JpaRepository<BiddingSession, String> {
    //    @Query("SELECT bs FROM BiddingSession bs JOIN bs.tripDetails.driverDetailsList drivers WHERE drivers.participantId = :driverId AND drivers.role = 'DRIVER' AND bs.status = 'ACTIVE'")
    @Query("SELECT bs FROM BiddingSession bs " +
            "JOIN bs.tripDetails.driverDetailsList drivers " +
            "LEFT JOIN BidOffer bo ON bo.biddingSession.sessionId = bs.sessionId " +
            "                      AND bo.driverId = :driverId " +
            "WHERE drivers.participantId = :driverId " +
            "AND drivers.role = 'DRIVER' " +
            "AND bs.status <> 'ENDED' " +
            "AND CURRENT_TIMESTAMP < bs.sessionTimeoutAt " +
            "AND bo.driverStatus <> 'REJECT'")
    List<BiddingSession> findActiveSessionsByDriverId(@Param("driverId") String driverId);

    @Query("SELECT COUNT(bs) FROM BiddingSession bs " +
            "WHERE bs.passengerId = :passengerId " +
            "AND bs.status = 'ACTIVE' " +
            "AND CURRENT_TIMESTAMP < bs.sessionTimeoutAt")
    long countActiveSessionsByPassengerId(@Param("passengerId") String passengerId);
}