package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Entity
@Table(name = "bidding_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiddingConfig extends AuditableEntity {
    @Id
    private String id;

    private Integer sessionTimeoutMinutes;
    private Integer participantTimeoutSeconds;
    private Integer maxCounterBids;
//    private Boolean biddingEnabled;
}