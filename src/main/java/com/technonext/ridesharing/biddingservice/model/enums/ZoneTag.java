package com.technonext.ridesharing.biddingservice.model.enums;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ZoneTag {

    @JsonProperty("high_request_zone") HIGH_REQUEST_ZONE,
    @JsonProperty("low_request_zone") LOW_REQUEST_ZONE,
    @JsonProperty("peak_hour_zone") PEAK_HOUR_ZONE,
    @JsonProperty("high_cancellation_zone") HIGH_CANCELLATION_ZONE,
    @JsonProperty("low_cancellation_zone") LOW_CANCELLATION_ZONE,
    @JsonProperty("mid_cancellation_zone") MID_CANCELLATION_ZONE,
    @JsonProperty("high_drop_off_zone") HIGH_DROP_OFF_ZONE,
    @JsonProperty("restricted_drop_off_zone") RESTRICTED_DROP_OFF_ZONE,
    @JsonProperty("no_stopping_zone") NO_STOPPING_ZONE,
    @JsonProperty("driver_dense_zone") DRIVER_DENSE_ZONE,
    @JsonProperty("driver_scarcity_zone") DRIVER_SCARCITY_ZONE,
    @JsonProperty("driver_wait_zone") DRIVER_WAIT_ZONE,
    @JsonProperty("access_restricted_zone") ACCESS_RESTRICTED_ZONE,
    @JsonProperty("dead_end_zone") DEAD_END_ZONE,
    @JsonProperty("event_zone") EVENT_ZONE,
    @JsonProperty("festival_campaign_zone") FESTIVAL_CAMPAIGN_ZONE,
    @JsonProperty("weather_impact_zone") WEATHER_IMPACT_ZONE,
    @JsonProperty("manual_pickup_zone") MANUAL_PICKUP_ZONE,
    @JsonProperty("multi_option_pickup_zone") MULTI_OPTION_PICKUP_ZONE,
    @JsonProperty("unsafe_zone") UNSAFE_ZONE,
    @JsonProperty("preferred_zone") PREFERRED_ZONE

}
