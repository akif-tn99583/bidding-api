package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum PassengerType {

    @JsonProperty("self") SELF,
    @JsonProperty("other") OTHER

}
