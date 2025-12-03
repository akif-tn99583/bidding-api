package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "session_locations")
@Getter
@Setter
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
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
    private Integer stoppageOrder;

    // Read-only reference to TripDetails
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_details_id", insertable = false, updatable = false)
    private TripDetails tripDetails;
}
