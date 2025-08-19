package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum AutoAcceptReason {
    @JsonProperty("criteria_met") CRITERIA_MET,
    @JsonProperty("preferred_driver") PREFERRED_DRIVER,
    @JsonProperty("timeout_approaching") TIMEOUT_APPROACHING,
    @JsonProperty("no_qualifying_bids_yet") NO_QUALIFYING_BIDS_YET
}
