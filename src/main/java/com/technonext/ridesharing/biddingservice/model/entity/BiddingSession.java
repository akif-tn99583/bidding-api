package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.enums.SessionStatus;
import com.technonext.ridesharing.biddingservice.model.enums.SelectionMethod;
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
@Table(name = "bidding_sessions", schema = "bidding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiddingSession {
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

    @OneToMany(mappedBy = "session", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<BidOffer> bids;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column
    private LocalDateTime completedAt;

    @Column
    private String cancellationReason;
}