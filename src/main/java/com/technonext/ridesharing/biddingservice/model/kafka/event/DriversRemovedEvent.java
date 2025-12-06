package com.technonext.ridesharing.biddingservice.model.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriversRemovedEvent {
    private String sessionId;
    private List<String> removedDriverIds;
    private String message;
    private String reason; // e.g., "MATCHED_ELSEWHERE"
}