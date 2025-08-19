package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ScheduleType {

    @JsonProperty("on_demand") ON_DEMAND,
    @JsonProperty("scheduled") SCHEDULED

}
