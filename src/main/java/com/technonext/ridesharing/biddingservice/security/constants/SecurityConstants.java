package com.technonext.ridesharing.biddingservice.security.constants;

import com.technonext.ridesharing.biddingservice.constant.ApiRoutes;

import java.util.Arrays;

import static com.technonext.ridesharing.biddingservice.constant.ApiRoutes.API_VERSION_V1;

public final class SecurityConstants {

    // Private constructor to prevent instantiation
    private SecurityConstants() {
    }

    // Swagger UI endpoints
    private static final String[] SWAGGER_URLS = {
            "/api-docs/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-resources/**",
            "/webjars/**"
    };

    // Authentication endpoints - private as requested
    private static final String[] PUBLIC_AUTH_URLS = {
            API_VERSION_V1 + ApiRoutes.BidController.GET_ACTIVE_BIDS,
            API_VERSION_V1 + ApiRoutes.BidController.ACT_ON_BID,
            API_VERSION_V1 + ApiRoutes.BidController.CREATE_BID,
            API_VERSION_V1 + ApiRoutes.BiddingSessionController.CREATE_SESSION,
            API_VERSION_V1 + ApiRoutes.BiddingSessionController.GET_SESSION_DETAILS,
            API_VERSION_V1 + ApiRoutes.BiddingSessionController.CANCEL_SESSION,
            API_VERSION_V1 + ApiRoutes.BiddingSessionController.EXTEND_SESSION,
            API_VERSION_V1 + ApiRoutes.BiddingSessionController.ADD_DRIVERS,
            API_VERSION_V1 + ApiRoutes.BiddingSessionController.END_SESSION
    };

    private static final String[] ACTUATOR_URLS = {
        "/actuator/**"
    };

    // Public API endpoints - private as requested
    private static final String[] PUBLIC_API_URLS = {
            "/api/public/**",
            "/debug/**"
    };

    // All public URLs combined - private as requested
    private static final String[] PUBLIC_URLS = combine(
            SWAGGER_URLS,
            PUBLIC_AUTH_URLS,
            PUBLIC_API_URLS,
            ACTUATOR_URLS
    );

    // Helper method to combine string arrays
    private static String[] combine(String[]... arrays) {
        return Arrays.stream(arrays)
                .flatMap(Arrays::stream)
                .toArray(String[]::new);
    }

    // Public method to access the private PUBLIC_URLS
    public static String[] getPublicUrls() {
        return PUBLIC_URLS.clone(); // Return a copy to prevent modification
    }

    // Public method to check if a path is public
    public static boolean isPublicUrl(String path) {
        // Convert ant-style pattern to a simple prefix check
        for (String publicUrl : PUBLIC_URLS) {
            String prefix = publicUrl.replace("/**", "");
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}