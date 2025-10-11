package com.technonext.ridesharing.biddingservice.model.entity;

import com.technonext.ridesharing.biddingservice.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.model.entity.base.AuditableEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;

@Entity
@Table(name = "session_participants")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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
}