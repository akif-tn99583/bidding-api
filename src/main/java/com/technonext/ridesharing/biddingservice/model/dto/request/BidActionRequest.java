package com.technonext.ridesharing.biddingservice.model.dto.request;

import jakarta.validation.constraints.NotBlank;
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

    @NotBlank(message = "Action must be provided")
    private String action; // ACCEPT, REJECT, COUNTER, CANCEL

    private BigDecimal counterAmount; // Only used if action=COUNTER
}
