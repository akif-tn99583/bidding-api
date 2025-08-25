package com.technonext.ridesharing.biddingservice.security.grpc;

import com.technonext.ridesharing.biddingservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.biddingservice.security.jwt.DriverUserDetails;
import com.technonext.ridesharing.biddingservice.security.jwt.JwtTokenProvider;
import io.grpc.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Log4j2
@RequiredArgsConstructor
public class JwtGrpcAuthInterceptor implements ServerInterceptor {

    private static final Metadata.Key<String> AUTHORIZATION =
        Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);

    private final JwtTokenProvider jwtTokenProvider;

    // Method permissions map
    private static final Map<String, Predicate<List<SimpleGrantedAuthority>>> METHOD_PERMISSIONS = new HashMap<>();

    static {
        // Configure method permissions
        METHOD_PERMISSIONS.put(
            "com.technonext.ridesharing.biddingservice/FindNearbyDrivers",
            authorities -> hasRole(authorities, AuthorityConstants.ROLE_USER)
        );

        METHOD_PERMISSIONS.put(
            "com.technonext.ridesharing.biddingservice/UpdateLocation",
            authorities -> hasRole(authorities, AuthorityConstants.ROLE_DRIVER)
        );
    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
        ServerCall<ReqT, RespT> call,
        Metadata headers,
        ServerCallHandler<ReqT, RespT> next) {

        String methodName = call.getMethodDescriptor().getFullMethodName();
        log.debug("Intercepting gRPC call to: {}", methodName);

        // Check if authorization is required for this method
        if (!requiresAuthorization(methodName)) {
            return next.startCall(call, headers);
        }

        try {
            // Extract and validate token
            String token = extractToken(headers);
            if (token == null || !jwtTokenProvider.validateToken(token)) {
                throw Status.UNAUTHENTICATED.withDescription("Invalid or missing JWT token").asRuntimeException();
            }

            // Extract user details from token
            String userId = jwtTokenProvider.getUserIdFromToken(token);
            String username = jwtTokenProvider.getUsernameFromToken(token);
            String userType = jwtTokenProvider.getUserTypeFromToken(token);
            String deviceId = jwtTokenProvider.getDeviceIdFromToken(token);
            String mobileNumber = jwtTokenProvider.getMobileNumberFromToken(token);
            List<SimpleGrantedAuthority> authorities = jwtTokenProvider.getAuthorities(token);

            // Check if user has required permissions for this method
            if (!hasPermission(methodName, authorities)) {
                throw Status.PERMISSION_DENIED
                    .withDescription("User lacks permission to access this method")
                    .asRuntimeException();
            }

            // Create user details and set in security context
            DriverUserDetails userDetails = new DriverUserDetails(
                userId, username, userType, mobileNumber, deviceId, authorities);

            JwtGrpcAuthenticationToken authentication =
                new JwtGrpcAuthenticationToken(userDetails, authorities);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Create context listener to clear security context after call
            return new ForwardingServerCallListener.SimpleForwardingServerCallListener<ReqT>(
                next.startCall(call, headers)) {
                @Override
                public void onComplete() {
                    SecurityContextHolder.clearContext();
                    super.onComplete();
                }

                @Override
                public void onCancel() {
                    SecurityContextHolder.clearContext();
                    super.onCancel();
                }
            };
        } catch (StatusRuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error during gRPC authentication", e);
            throw Status.INTERNAL
                .withDescription("Internal authentication error")
                .asRuntimeException();
        }
    }

    private String extractToken(Metadata headers) {
        String authHeader = headers.get(AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return authHeader.substring(7); // Remove "Bearer " prefix
    }

    private boolean requiresAuthorization(String methodName) {
        return METHOD_PERMISSIONS.containsKey(methodName);
    }

    private boolean hasPermission(String methodName, List<SimpleGrantedAuthority> authorities) {
        Predicate<List<SimpleGrantedAuthority>> permissionCheck = METHOD_PERMISSIONS.get(methodName);
        return permissionCheck != null && permissionCheck.test(authorities);
    }

    private static boolean hasRole(List<SimpleGrantedAuthority> authorities, String role) {
        return authorities.stream()
            .anyMatch(authority -> authority.getAuthority().equals(role));
    }
}