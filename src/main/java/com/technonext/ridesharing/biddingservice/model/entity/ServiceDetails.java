package com.technonext.ridesharing.biddingservice.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "service_details", schema = "bidding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceDetails {
    @Id
    private String id;

    private String serviceType;
    private String serviceOption;
    private String bookingType;
    private String serviceCategory;
    private String tripType;
    private String scheduleType;
}