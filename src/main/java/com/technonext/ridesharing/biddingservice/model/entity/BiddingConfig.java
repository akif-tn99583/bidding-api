package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bidding_config")
@Getter
@Setter
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class BiddingConfig extends AuditableEntity {
    @Id
    private String id;

    private Integer sessionTimeoutMinutes;
    private Integer participantTimeoutSeconds;
    private Integer maxCounterBids;
}