package com.technonext.ridesharing.biddingservice.model.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "bidding_config", schema = "bidding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiddingConfig {
    @Id
    private String id;

    private Integer sessionTimeoutMinutes;
    private Integer participantTimeoutSeconds;
    private Integer maxCounterBids;
//    private Boolean biddingEnabled;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}