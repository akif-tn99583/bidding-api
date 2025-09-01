package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.enums.BidStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bid_offers", schema = "bidding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BidOffer {
    @Id
    private String bidId;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String driverId;

    @Column
    private BigDecimal amount;

    @Column
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BidStatus userStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BidStatus driverStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private BiddingSession session;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}