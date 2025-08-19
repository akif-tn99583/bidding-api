package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum BidCompletionStatus {
    @JsonProperty("driver_selected") DRIVER_SELECTED,
    @JsonProperty("auto_accepted") AUTO_ACCEPTED,
    @JsonProperty("expired") EXPIRED,
    @JsonProperty("cancelled") CANCELLED,
    @JsonProperty("no_bids_received") NO_BIDS_RECEIVED
}
