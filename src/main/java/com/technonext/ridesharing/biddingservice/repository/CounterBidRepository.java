package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.CounterBid;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CounterBidRepository extends CassandraRepository<CounterBid, String> {

    @Query("SELECT * FROM counter_bids WHERE bidding_id = ?0")
    List<CounterBid> findByBiddingId(String biddingId);

    @Query("SELECT * FROM counter_bids WHERE target_driver_id = ?0")
    List<CounterBid> findByTargetDriverId(String driverId);

    @Query("SELECT * FROM counter_bids WHERE bidding_id = ?0 AND rider_id = ?1")
    List<CounterBid> findByBiddingIdAndRiderId(String biddingId, String riderId);

    @Query("SELECT COUNT(*) FROM counter_bids WHERE bidding_id = ?0 AND rider_id = ?1")
    long countByBiddingIdAndRiderId(String biddingId, String riderId);

    @Query("SELECT * FROM counter_bids WHERE bidding_id = ?0 AND target_driver_id = ?1 ORDER BY sent_at DESC LIMIT 1")
    Optional<CounterBid> findTopByBiddingIdAndTargetDriverIdOrderBySentAtDesc(String biddingId, String targetDriverId);
}