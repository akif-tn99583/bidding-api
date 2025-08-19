package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum BidResponseType {
    @JsonProperty("accepted") ACCEPTED,
    @JsonProperty("rejected") REJECTED,
    @JsonProperty("modified") MODIFIED,
    @JsonProperty("counter_proposed") COUNTER_PROPOSED
}
