package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum BidStatus {
    @JsonProperty("initiated") INITIATED,
    @JsonProperty("drivers_notified") DRIVERS_NOTIFIED,
    @JsonProperty("bids_received") BIDS_RECEIVED,
    @JsonProperty("counter_bidding") COUNTER_BIDDING,
    @JsonProperty("driver_selected") DRIVER_SELECTED,
    @JsonProperty("auto_accepted") AUTO_ACCEPTED,
    @JsonProperty("expired") EXPIRED,
    @JsonProperty("cancelled") CANCELLED,
    @JsonProperty("completed") COMPLETED
}
