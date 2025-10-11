package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.mapping.AbstractUserDefinedType;

import java.util.List;

@Entity
@Table(name = "trip_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripDetails extends AuditableEntity {
    @Id
    private String id;

    private String tripId;
    private String clientTripRequestId;
    private String tripSearchId;
    private String batchNumber;
    private String requestId;
    private String searchId;
    private String seatCapacity;
    private String displayName;
    private String description;
    private String tags;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "bidding_config_id")
    private BiddingConfig biddingConfig;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "service_details_id")
    private ServiceDetails service;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "fare_details_id")
    private FareDetails fare;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "promo_details_id")
    private PromoDetails promo;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "source_location_id")
    private SessionLocation sourceLocation;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "pickup_location_id")
    private SessionLocation pickup;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "drop_location_id")
    private SessionLocation drop;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "destination_location_id")
    private SessionLocation destination;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "trip_details_id")
    private List<SessionLocation> stoppages;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_participant_id")
    private SessionParticipant userDetails;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "trip_details_id")
    private List<SessionParticipant> driverDetailsList;
}