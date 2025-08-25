package com.technonext.ridesharing.biddingservice.security.grpc;

import com.technonext.ridesharing.biddingservice.security.jwt.DriverUserDetails;
import com.technonext.ridesharing.biddingservice.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

@RequiredArgsConstructor
public class JwtGrpcAuthenticationProvider implements AuthenticationProvider {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        // If it's already our token type and already authenticated, just return it
        if (authentication instanceof JwtGrpcAuthenticationToken && authentication.isAuthenticated()) {
            return authentication;
        }

        // Handle token string as principal or credentials
        String token = null;
        if (authentication.getPrincipal() instanceof String) {
            token = (String) authentication.getPrincipal();
        } else if (authentication.getCredentials() instanceof String) {
            token = (String) authentication.getCredentials();
        }

        if (token == null) {
            throw new BadCredentialsException("No token provided");
        }

        if (!jwtTokenProvider.validateToken(token)) {
            throw new BadCredentialsException("Invalid JWT token");
        }

        // Extract user information from token
        String userId = jwtTokenProvider.getUserIdFromToken(token);
        String username = jwtTokenProvider.getUsernameFromToken(token);
        String userType = jwtTokenProvider.getUserTypeFromToken(token);
        String deviceId = jwtTokenProvider.getDeviceIdFromToken(token);
        String mobileNumber = jwtTokenProvider.getMobileNumberFromToken(token);
        List<SimpleGrantedAuthority> authorities = jwtTokenProvider.getAuthorities(token);

        // Create user details
        DriverUserDetails userDetails = new DriverUserDetails(
            userId, username, userType, mobileNumber, deviceId, authorities);

        // Return our authentication token
        return new JwtGrpcAuthenticationToken(userDetails, authorities, token);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return JwtGrpcAuthenticationToken.class.isAssignableFrom(authentication);
    }
}