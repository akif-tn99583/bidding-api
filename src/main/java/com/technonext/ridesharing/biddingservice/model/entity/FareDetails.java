package com.technonext.ridesharing.biddingservice.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "fare_details", schema = "bidding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FareDetails {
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