package com.technonext.ridesharing.biddingservice.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "promo_details", schema = "bidding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoDetails {
    @Id
    private String id;

    private Boolean isChanged;
    private Integer suggestedPromoCampId;
    private Integer appliedPromoCampId;
}
