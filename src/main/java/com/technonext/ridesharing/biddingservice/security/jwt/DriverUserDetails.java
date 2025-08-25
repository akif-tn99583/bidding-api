package com.technonext.ridesharing.biddingservice.security.jwt;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Getter
public class DriverUserDetails implements UserDetails {
    private final String userId;
    private final String username;
    private final String userType;
    private final String mobileNumber;
    private final String deviceId;
    private final Collection<? extends GrantedAuthority> authorities;

    // For JWT authentication, we don't need password in the security context
    private static final String EMPTY_PASSWORD = "";

    public DriverUserDetails(
        String userId,
        String username,
        String userType,
        String mobileNumber,
        String deviceId,
        Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.username = username;
        this.userType = userType;
        this.mobileNumber = mobileNumber;
        this.deviceId = deviceId;
        this.authorities = authorities;
    }

    // Required UserDetails methods
    @Override
    public String getPassword() {
        return EMPTY_PASSWORD; // Not needed for JWT authentication
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}