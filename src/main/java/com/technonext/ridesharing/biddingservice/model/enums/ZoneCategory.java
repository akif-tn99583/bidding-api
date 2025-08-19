package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ZoneCategory {

    @JsonProperty("sports_zone") SPORTS_ZONE,
    @JsonProperty("airport_zone") AIRPORT_ZONE,
    @JsonProperty("restaurant_zone") RESTAURANT_ZONE

}
