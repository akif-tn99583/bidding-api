package com.technonext.ridesharing.biddingservice.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "session_locations", schema = "bidding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionLocation {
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