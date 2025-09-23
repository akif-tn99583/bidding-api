package com.technonext.ridesharing.biddingservice.model.kafka.command;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EndSessionCommand {
    private String sessionId;
}