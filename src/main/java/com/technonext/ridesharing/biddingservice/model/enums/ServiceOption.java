package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public enum ServiceOption {

    @JsonProperty("economy") ECONOMY,
    @JsonProperty("prime") PRIME,
    @JsonProperty("xl") XL,
    @JsonProperty("xl_plus") XL_PLUS;

    @JsonCreator
    public static ServiceOption fromString(String value) {
        return ServiceOption.valueOf(value.toUpperCase());
    }

}
