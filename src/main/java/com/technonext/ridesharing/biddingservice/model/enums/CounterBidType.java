package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum CounterBidType {
    @JsonProperty("targeted") TARGETED,
    @JsonProperty("broadcast") BROADCAST
}
