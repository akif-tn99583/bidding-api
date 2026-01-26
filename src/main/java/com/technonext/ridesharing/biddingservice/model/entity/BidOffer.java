package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.enums.BidStatus;
import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bid_offers")
@Getter
@Setter
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class BidOffer extends AuditableEntity {
    @Id
    private String bidId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private BiddingSession biddingSession;

    @Column(nullable = false)
    private String userId;    // Always the passenger

    @Column(nullable = false)
    private String driverId;  // Always the driver

    @Column
    private BigDecimal amount;

    @Column
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BidStatus userStatus;     // User's view of bid

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BidStatus driverStatus;   // Driver's view of bid

    @Column(nullable = false)
    @Builder.Default
    private String lifecycleStatus = "ACTIVE";  // System-level status

    @Column
    private Double distanceToPickUp;

    @Column
    private Integer timeToPickUp;

    @Column
    private Double pickUpToDropOffDistance;

    @Column
    private Integer pickUpToDropOffTime;

    // ⭐ NEW FIELDS
    @Column
    private LocalDateTime userTimeoutAt;    // When user must respond by

    @Column
    private LocalDateTime driverTimeoutAt;  // When driver must respond by
}