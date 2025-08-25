package com.technonext.ridesharing.biddingservice.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidRequest {

    @NotBlank(message = "Session ID is required")
    private String sessionId;

    @NotNull(message = "Bid amount cannot be null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Bid amount must be greater than 0")
    private BigDecimal amount;

    private String currency;

    private String note;
}
