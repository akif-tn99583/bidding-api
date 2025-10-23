package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fare_details")
@Getter
@Setter
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class FareDetails extends AuditableEntity {
    @Id
    private String id;

    private Integer actualSuggestedFare;
    private Integer suggestedFare;
    private Integer maxFare;
    private Integer minFare;
    private String increaseSteps;
    private String decreaseSteps;
    private String currency;
}