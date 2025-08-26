package com.technonext.ridesharing.biddingservice.model.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidActionRequest {

    private String action;              // e.g. ACCEPT, REJECT, COUNTER
    private BigDecimal counterAmount;   // only applicable if action = COUNTER
    private String message;             // optional note or counter message
}
