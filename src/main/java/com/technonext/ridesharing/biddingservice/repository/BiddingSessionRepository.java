package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BiddingSessionRepository extends JpaRepository<BiddingSession, String> {

    @Query("SELECT DISTINCT bs FROM BiddingSession bs " +
            "JOIN bs.tripDetails.driverDetailsList drivers " +
            "LEFT JOIN bs.bids b ON b.driverId = :driverId " +
            "WHERE drivers.participantId = :driverId " +
            "AND drivers.role = 'DRIVER' " +
            "AND (bs.status = 'ACTIVE' OR bs.status = 'COMPLETED') " +
            "AND :currentTime < bs.sessionTimeoutAt " +
            "AND (b.lifecycleStatus = 'ACTIVE' OR b.lifecycleStatus IS NULL) " +
            "AND (b.driverStatus != 'REJECT' OR b.driverStatus IS NULL) " +
            "AND (b.driverTimeoutAt IS NULL OR b.driverTimeoutAt > :currentTime)")
    List<BiddingSession> findActiveSessionsByDriverId(@Param("driverId") String driverId, @Param("currentTime") LocalDateTime currentTime);

    @Query("SELECT COUNT(bs) FROM BiddingSession bs " +
            "WHERE bs.passengerId = :passengerId " +
            "AND bs.status = 'ACTIVE' " +
            "AND CURRENT_TIMESTAMP < bs.sessionTimeoutAt")
    long countActiveSessionsByPassengerId(@Param("passengerId") String passengerId);
}