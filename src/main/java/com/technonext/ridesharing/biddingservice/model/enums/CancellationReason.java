package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CancellationReason {
    @JsonProperty("rider_cancelled") RIDER_CANCELLED,
    @JsonProperty("system_error") SYSTEM_ERROR,
    @JsonProperty("no_drivers_available") NO_DRIVERS_AVAILABLE,
    @JsonProperty("timeout") TIMEOUT,
    @JsonProperty("emergency") EMERGENCY
}
