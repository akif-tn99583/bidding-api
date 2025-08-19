package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.DriverBid;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverBidRepository extends CassandraRepository<DriverBid, String> {

    @Query("SELECT * FROM driver_bids WHERE bidding_id = ?0")
    List<DriverBid> findByBiddingId(String biddingId);

    @Query("SELECT * FROM driver_bids WHERE driver_id = ?0")
    List<DriverBid> findByDriverId(String driverId);

    @Query("SELECT * FROM driver_bids WHERE bidding_id = ?0 AND driver_id = ?1")
    Optional<DriverBid> findByBiddingIdAndDriverId(String biddingId, String driverId);

    @Query("SELECT * FROM driver_bids WHERE bidding_id = ?0 AND is_withdrawn = false")
    List<DriverBid> findActiveBidsForBidding(String biddingId);

    @Query("SELECT * FROM driver_bids WHERE bidding_id = ?0 AND driver_id = ?1 AND is_withdrawn = false")
    boolean existsByBiddingIdAndDriverIdAndIsWithdrawnFalse(String biddingId, String driverId);

    @Query("SELECT COUNT(*) FROM driver_bids WHERE bidding_id = ?0 AND is_withdrawn = false")
    long countByBiddingIdAndIsWithdrawnFalse(String biddingId);

    @Query("SELECT COUNT(*) FROM driver_bids")
    long count();
}