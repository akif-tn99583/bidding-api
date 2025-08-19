package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BiddingSession;
import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.cassandra.repository.AllowFiltering;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BiddingSessionRepository extends CassandraRepository<BiddingSession, String> {

    @Query("SELECT * FROM bidding_sessions WHERE bidding_id = ?0")
    Optional<BiddingSession> findByBiddingId(String biddingId);

    @Query("SELECT * FROM bidding_sessions WHERE trip_search_id = ?0")
    @AllowFiltering
    Optional<BiddingSession> findByTripSearchId(String tripSearchId);

    @Query("SELECT * FROM bidding_sessions WHERE rider_id = ?0")
    @AllowFiltering
    List<BiddingSession> findByRiderId(String riderId);

    @Query("SELECT * FROM bidding_sessions WHERE status = ?0")
    @AllowFiltering
    List<BiddingSession> findByStatus(BidStatus status);

    @Query("SELECT * FROM bidding_sessions WHERE rider_id = ?0 AND status = ?1")
    @AllowFiltering
    List<BiddingSession> findByRiderIdAndStatus(String riderId, BidStatus status);

    @Query("SELECT * FROM bidding_sessions WHERE status IN ?0")
    @AllowFiltering
    List<BiddingSession> findByStatusIn(List<BidStatus> statuses);

    @Query("SELECT COUNT(*) FROM bidding_sessions WHERE trip_search_id = ?0 AND status IN ?1 ALLOW FILTERING")
    Long countByTripSearchIdAndStatusIn(String tripSearchId, List<BidStatus> statuses);


    @Query("SELECT * FROM bidding_sessions WHERE expiry_time < ?0 AND status IN ?1")
    @AllowFiltering
    List<BiddingSession> findExpiredSessions(LocalDateTime currentTime, List<BidStatus> activeStatuses);

    @Query("SELECT * FROM bidding_sessions WHERE created_at >= ?0 AND created_at <= ?1")
    @AllowFiltering
    List<BiddingSession> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    // More efficient queries for performance
    @Query("SELECT * FROM bidding_sessions WHERE created_at >= ?0 AND status = ?1")
    @AllowFiltering
    List<BiddingSession> findRecentSessionsByStatus(LocalDateTime since, BidStatus status);

    @Query("SELECT * FROM bidding_sessions WHERE expiry_time < ?0 LIMIT 100")
    @AllowFiltering
    List<BiddingSession> findRecentExpiredSessions(LocalDateTime currentTime);

    // Use secondary index for better performance on status queries
    @Query("SELECT * FROM bidding_sessions WHERE status = ?0 AND expiry_time < ?1 LIMIT 50")
    @AllowFiltering
    List<BiddingSession> findExpiredSessionsByStatus(BidStatus status, LocalDateTime currentTime);
}