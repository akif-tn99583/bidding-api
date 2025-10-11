package com.technonext.ridesharing.biddingservice.model.common;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class ErrorResponse {

    // Context information
    private String path;
    private String entityName;

    // Detailed/nested information
    private Map<String, String> fields;
}