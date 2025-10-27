package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "session_participants")
@Getter
@Setter
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class SessionParticipant extends AuditableEntity {
    @Id
    private String id;

    private String participantId;

    @Enumerated(EnumType.STRING)
    private ParticipantRole role;

    private String fullName;
    private String mobileNumber;
    private String profilePicturePath;
    private Double rating;
    private Double currentLatitude;
    private Double currentLongitude;

    // Unified preference fields
    private Boolean biddingEnabled;
    private Boolean autoAccept;
    private BigDecimal preferredFare;
    private String preferredFareCurrency;

    // Read-only reference to TripDetails
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_details_id", insertable = false, updatable = false)
    private TripDetails tripDetails;

    // Todo: Move to proper table
    // Driver metadata
    private String totalRide;

    // Todo: Normalize later
    // Driver vehicle metadata
    private String serviceType;
    private String serviceOption;
    private String name;
    private String model;
    private String brand;
    private Integer year;
    private String color;
    private String numberPlate;
}