package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum SelectionMethod {
    @JsonProperty("auto_accepted") AUTO_ACCEPTED,
    @JsonProperty("rider_manual") RIDER_MANUAL,
    @JsonProperty("counter_bid_accepted") COUNTER_BID_ACCEPTED,
    @JsonProperty("timeout_best_bid") TIMEOUT_BEST_BID
}
