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
    private String sessionId;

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

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}