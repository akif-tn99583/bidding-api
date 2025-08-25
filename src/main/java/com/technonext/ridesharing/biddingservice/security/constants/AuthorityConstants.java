package com.technonext.ridesharing.biddingservice.security.constants;

/**
 * Constants for Spring Security authorities.
 */
public final class AuthorityConstants {

    // Standard Spring Security roles (with ROLE_ prefix)
    public static final String ROLE_DRIVER = "ROLE_DRIVER";
    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    // Prevent instantiation
    private AuthorityConstants() {}

}