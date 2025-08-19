package com.technonext.ridesharing.biddingservice.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.cassandra.core.mapping.CassandraType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("bid_events")
public class BidEvent {

    @PrimaryKey
    private String id;

    @Column("bidding_id")
    private String biddingId;

    @Column("event_type")
    private String eventType;

    @Column("actor_id")
    private String actorId;

    @Column("actor_type")
    private String actorType;

    @Column("event_details")
    @CassandraType(type = CassandraType.Name.MAP, typeArguments = {CassandraType.Name.TEXT, CassandraType.Name.TEXT})
    private Map<String, String> eventDetails; // Changed from Map<String, Object> to Map<String, String>

    @Column("timestamp")
    private LocalDateTime timestamp;

    @Column("description")
    private String description;
}