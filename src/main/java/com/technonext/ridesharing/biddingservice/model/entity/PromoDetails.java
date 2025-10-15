package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "promo_details")
@Getter
@Setter
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class PromoDetails extends AuditableEntity {
    @Id
    private String id;

    private Boolean isChanged;
    private Integer suggestedPromoCampId;
    private Integer appliedPromoCampId;
}
