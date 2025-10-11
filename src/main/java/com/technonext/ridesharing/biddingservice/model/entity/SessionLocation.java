package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "session_locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionLocation extends AuditableEntity {
    @Id
    private String id;

    private Double latitude;
    private Double longitude;
    private String address;
    private String category;
    private String source;
    private String accuracy;
    private String placeId;
}