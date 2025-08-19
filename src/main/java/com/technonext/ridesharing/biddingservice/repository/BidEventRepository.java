package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.BidEvent;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidEventRepository extends CassandraRepository<BidEvent, String> {

    @Query("SELECT * FROM bid_events WHERE bidding_id = ?0 ORDER BY timestamp ASC")
    List<BidEvent> findByBiddingIdOrderByTimestampAsc(String biddingId);

    @Query("SELECT * FROM bid_events WHERE bidding_id = ?0 AND event_type = ?1 ORDER BY timestamp ASC")
    List<BidEvent> findByBiddingIdAndEventTypeOrderByTimestampAsc(String biddingId, String eventType);

    @Query("SELECT * FROM bid_events WHERE event_type = ?0")
    List<BidEvent> findByEventType(String eventType);
}