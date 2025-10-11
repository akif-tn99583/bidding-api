package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "promo_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromoDetails extends AuditableEntity {
    @Id
    private String id;

    private Boolean isChanged;
    private Integer suggestedPromoCampId;
    private Integer appliedPromoCampId;
}
