package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.enums.CounterBidType;
import com.technonext.ridesharing.biddingservice.model.enums.BidResponseType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.Table;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Column;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("counter_bids")
public class CounterBid {

    @PrimaryKey
    private String id;

    @Column("bidding_id")
    private String biddingId;

    @Column("rider_id")
    private String riderId;

    @Column("target_driver_id")
    private String targetDriverId; // null for broadcast

    @Column("counter_bid_type")
    private CounterBidType counterBidType;

    @Column("counter_fare")
    private BigDecimal counterFare;

    @Column("rider_message")
    private String riderMessage;

    @Column("additional_requests")
    private List<String> additionalRequests;

    @Column("max_wait_time_minutes")
    private Integer maxWaitTimeMinutes;

    @Column("sent_at")
    private LocalDateTime sentAt;

    @Column("expiry_time")
    private LocalDateTime expiryTime;

    @Column("driver_response_id")
    private String driverResponseId; // if driver responded

    @Column("response_type")
    private BidResponseType responseType;

    @Column("final_fare")
    private BigDecimal finalFare;

    @Column("driver_message")
    private String driverMessage;

    @Column("responded_at")
    private LocalDateTime respondedAt;

    @Column("additional_commitments")
    private List<String> additionalCommitments;
}