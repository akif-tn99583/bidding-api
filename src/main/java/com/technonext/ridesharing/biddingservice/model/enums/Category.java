package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Category {

    @JsonProperty("home") HOME,
    @JsonProperty("work") WORK,
    @JsonProperty("favorite") FAVORITE,
    @JsonProperty("history") HISTORY,
    @JsonProperty("poi") POI,
    @JsonProperty("landmark") LANDMARK,
    @JsonProperty("airport") AIRPORT,
    @JsonProperty("station") STATION,
    @JsonProperty("neighborhood") NEIGHBORHOOD,
    @JsonProperty("custom") CUSTOM

}

