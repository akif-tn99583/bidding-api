package com.technonext.ridesharing.biddingservice.security.util;

import com.technonext.ridesharing.biddingservice.security.grpc.JwtGrpcAuthenticationToken;
import com.technonext.ridesharing.biddingservice.security.jwt.DriverUserDetails;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecurityUtils {

    /**
     * Get the current user's ID from the security context.
     *
     * @return the user ID or empty if not authenticated
     */
//    public static Optional<String> getCurrentUserId() {
//        return getCurrentUserDetails()
//            .map(DriverUserDetails::getUserId);
//    }

    /**
     * Get the current user's ID from the security context or throw an exception
     * if not available.
     *
     * @return the user ID
     * @throws IllegalStateException if no authenticated user exists
     */
//    public static String getCurrentUserIdOrThrow() {
//        return getCurrentUserId()
//            .orElseThrow(() -> new IllegalStateException("User is not authenticated"));
//    }

    /**
     * Get the current user's type from the security context.
     *
     * @return the user type or empty if not authenticated
     */
    public static Optional<String> getCurrentUserType() {
        return getCurrentUserDetails()
            .map(DriverUserDetails::getUserType);
    }

    /**
     * Get the current device ID from the security context.
     *
     * @return the device ID or empty if not authenticated
     */
    public static Optional<String> getCurrentDeviceId() {
        return getCurrentUserDetails()
            .map(DriverUserDetails::getDeviceId);
    }

    /**
     * Get the current mobile number from the security context.
     *
     * @return the mobile number or empty if not authenticated
     */
    public static Optional<String> getCurrentMobileNumber() {
        return getCurrentUserDetails()
            .map(DriverUserDetails::getMobileNumber);
    }

    /**
     * Get the user details from the security context.
     *
     * @return the user details or empty if not authenticated
     */
    public static Optional<DriverUserDetails> getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() ||
            "anonymousUser".equals(authentication.getPrincipal())) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof DriverUserDetails) {
            return Optional.of((DriverUserDetails) principal);
        }

        return Optional.empty();
    }

    /**
     * Get the current user's access token from the security context
     *
     * @return Optional containing the JWT token or empty if not available
     */
    public static Optional<String> getCurrentAccessToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        // If we have a JwtGrpcAuthenticationToken, get the token from credentials
        if (authentication instanceof JwtGrpcAuthenticationToken) {
            Object credentials = authentication.getCredentials();
            if (credentials instanceof String) {
                return Optional.of((String) credentials);
            }
        }

        // If we have the token stored in the details
        if (authentication.getDetails() instanceof String) {
            return Optional.of((String) authentication.getDetails());
        }

        return Optional.empty();
    }

    public static String getCurrentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}