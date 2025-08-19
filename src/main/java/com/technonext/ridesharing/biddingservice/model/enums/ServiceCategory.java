package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ServiceCategory {

    @JsonProperty("ride") RIDE,
    @JsonProperty("delivery") DELIVERY

}

