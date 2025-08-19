package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.enums.BidCompletionStatus;
import com.technonext.ridesharing.biddingservice.model.enums.SelectionMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.Table;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.UserDefinedType;
import org.springframework.data.cassandra.core.mapping.Indexed;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("bidding_sessions")
public class BiddingSession {

    @PrimaryKey
    private String biddingId;

    @Column("trip_search_id")
    @Indexed
    private String tripSearchId;

    @Column("rider_id")
    @Indexed
    private String riderId;

    @Column("status")
    @Indexed
    private BidStatus status;

    @Column("selected_driver_id")
    private String selectedDriverId;

    @Column("final_agreed_fare")
    private BigDecimal finalAgreedFare;

    @Column("selection_method")
    private SelectionMethod selectionMethod;

    @Column("completion_status")
    private BidCompletionStatus completionStatus;

    @Column("invited_driver_ids")
    private List<String> invitedDriverIds;

    @Column("created_at")
    @Indexed
    private LocalDateTime createdAt;

    @Column("expiry_time")
    @Indexed
    private LocalDateTime expiryTime;

    @Column("completed_at")
    private LocalDateTime completedAt;

    @Column("auto_accept_enabled")
    private boolean autoAcceptEnabled;

    @Column("auto_accept_max_fare")
    private BigDecimal autoAcceptMaxFare;

    @Column("bid_timeout_seconds")
    private int bidTimeoutSeconds;

    @Column("max_counter_bids")
    private int maxCounterBids;

    @Column("trip_details")
    private TripDetails tripDetails;

    @Column("fare_estimate")
    private FareEstimate fareEstimate;

    @Column("promo_details")
    private PromoDetails promoDetails;

    @Column("trip_handover_token")
    private String tripHandoverToken;

    @Column("cancellation_reason")
    private String cancellationReason;

    @Column("special_instructions")
    private String specialInstructions;

    @UserDefinedType("trip_details")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TripDetails {
        private LocationInfo pickup;
        private LocationInfo dropOff;
        private List<LocationInfo> stoppages;
        private BigDecimal estimatedDistanceKm;
        private Integer estimatedDurationMinutes;
        private Integer pickupEtaMinutes;
    }

    @UserDefinedType("location_info")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationInfo {
        private BigDecimal latitude;
        private BigDecimal longitude;
        private String address;
        private ZoneInfo zoneInfo;
    }

    @UserDefinedType("zone_info")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ZoneInfo {
        private Integer zoneId;
        private String zoneName;
        private String zoneCode;
        private String zoneCategory;
        private List<String> zoneTags;
    }

    @UserDefinedType("fare_estimate")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareEstimate {
        private BigDecimal suggestedFare;
        private BigDecimal minFare;
        private BigDecimal maxFare;
        private String currency;
        private BigDecimal surgeMultiplier;
        private FareDetails fareDetails;
    }

    @UserDefinedType("fare_details")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FareDetails {
        private BigDecimal baseFare;
        private BigDecimal distanceFare;
        private BigDecimal timeFare;
        private BigDecimal safetyCoverageFee;
        private String fareCalculationType;
    }

    @UserDefinedType("promo_details")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PromoDetails {
        private boolean hasPromo;
        private String promoCode;
        private String discountType;
        private BigDecimal discountValue;
        private BigDecimal maxDiscountCap;
        private BigDecimal finalFareAfterPromo;
    }
}