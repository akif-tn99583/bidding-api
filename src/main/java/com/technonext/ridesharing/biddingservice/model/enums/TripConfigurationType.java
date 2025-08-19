package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum TripConfigurationType {

    @JsonProperty("city")
    CITY("city"),

    @JsonProperty("booking_type")
    BOOKING_TYPE("booking_type"),

    @JsonProperty("service_type")
    SERVICE_TYPE("service_type"),

    @JsonProperty("service_option")
    SERVICE_OPTION("service_option"),

    @JsonProperty("service_category")
    SERVICE_CATEGORY("service_category"),

    @JsonProperty("trip_type")
    TRIP_TYPE("trip_type"),

    @JsonProperty("schedule_type")
    SCHEDULE_TYPE("schedule_type");

    private final String value;

    TripConfigurationType(String value) {
        this.value = value;
    }

    @JsonCreator
    public static TripConfigurationType fromValue(String value) {
        for (TripConfigurationType type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown TripConfigurationType: " + value);
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}

