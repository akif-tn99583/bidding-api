package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public enum ServiceType {

    @JsonProperty("car") CAR,
    @JsonProperty("bike") BIKE,
    @JsonProperty("cng") CNG,
    @JsonProperty("walker") WALKER,
    @JsonProperty("cyclist") CYCLIST;

    public int getSeatCapacity() {
        return switch (this) {
            case CAR -> 4;
            case CNG -> 3;
            case BIKE -> 1;
            case WALKER, CYCLIST -> 0;
        };
    }
    @JsonCreator
    public static ServiceType fromString(String value) {
        return ServiceType.valueOf(value.toUpperCase());
    }

}
