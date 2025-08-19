package com.technonext.ridesharing.biddingservice.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.Table;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.UserDefinedType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("driver_bids")
public class DriverBid {

    @PrimaryKey
    private String id;

    @Column("bidding_id")
    private String biddingId;

    @Column("driver_id")
    private String driverId;

    @Column("proposed_fare")
    private BigDecimal proposedFare;

    @Column("estimated_arrival_minutes")
    private Integer estimatedArrivalMinutes;

    @Column("driver_message")
    private String driverMessage;

    @Column("additional_services")
    private List<String> additionalServices;

    @Column("vehicle_amenities")
    private List<String> vehicleAmenities;

    @Column("current_location")
    private DriverLocation currentLocation;

    @Column("submitted_at")
    private LocalDateTime submittedAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    @Column("is_withdrawn")
    private boolean isWithdrawn;

    @Column("withdrawal_reason")
    private String withdrawalReason;

    @Column("bid_rank")
    private Integer bidRank;

    @Column("is_recommended")
    private boolean isRecommended;

    @UserDefinedType("driver_location")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DriverLocation {
        private BigDecimal latitude;
        private BigDecimal longitude;
        private LocalDateTime updatedAt;
    }
}