package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.enums.SessionStatus;
import com.technonext.ridesharing.biddingservice.enums.SelectionMethod;
import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bidding_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiddingSession extends AuditableEntity {
    @Id
    private String sessionId;

    @Column(nullable = false)
    private String passengerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status;

    @Column(nullable = false)
    private LocalDateTime sessionTimeoutAt;

    @Column(nullable = false)
    private boolean autoAcceptEnabled;

    @Column
    private BigDecimal autoAcceptPrice;

    @Column
    private BigDecimal initialFare;

    @Column
    private String selectedDriverId;

    @Column
    private BigDecimal finalAgreedFare;

    @Enumerated(EnumType.STRING)
    private SelectionMethod selectionMethod;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "trip_details_id")
    private TripDetails tripDetails;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "bid_offers_id")
    private List<BidOffer> bids;

    @Column
    private LocalDateTime completedAt;

    @Column
    private String cancellationReason;
}