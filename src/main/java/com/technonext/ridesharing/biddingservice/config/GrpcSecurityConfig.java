package com.technonext.ridesharing.biddingservice.config;

import com.technonext.ridesharing.biddingservice.security.grpc.JwtGrpcAuthenticationProvider;
import com.technonext.ridesharing.biddingservice.security.grpc.JwtGrpcAuthenticationToken;
import com.technonext.ridesharing.biddingservice.security.jwt.JwtTokenProvider;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import net.devh.boot.grpc.server.security.authentication.GrpcAuthenticationReader;
import net.devh.boot.grpc.server.security.check.AccessPredicate;
import net.devh.boot.grpc.server.security.check.ManualGrpcSecurityMetadataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.core.Authentication;

import java.util.Collections;

@Configuration
public class GrpcSecurityConfig {

    @Bean
    public AuthenticationProvider jwtGrpcAuthenticationProvider(JwtTokenProvider jwtTokenProvider) {
        return new JwtGrpcAuthenticationProvider(jwtTokenProvider);
    }

    // Renamed the bean to avoid conflict
    @Bean
    public ProviderManager grpcAuthenticationManager(AuthenticationProvider jwtGrpcAuthenticationProvider) {
        return new ProviderManager(Collections.singletonList(jwtGrpcAuthenticationProvider));
    }

    @Bean
    public GrpcAuthenticationReader grpcAuthenticationReader() {
        return new BearerAuthenticationReader();
    }

    // Custom Bearer token reader that extracts JWT tokens from Authorization header
    static class BearerAuthenticationReader implements GrpcAuthenticationReader {
        private static final String PREFIX = "Bearer ";
        private static final Metadata.Key<String> AUTHORIZATION =
            Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);

        @Override
        public Authentication readAuthentication(ServerCall<?, ?> call, Metadata headers) {
            final String header = headers.get(AUTHORIZATION);

            if (header != null && header.startsWith(PREFIX)) {
                final String token = header.substring(PREFIX.length());
                return new JwtGrpcAuthenticationToken(null, null, token);
            }

            return null;
        }
    }

    @Bean
    public ManualGrpcSecurityMetadataSource grpcSecurityMetadataSource() {
        final ManualGrpcSecurityMetadataSource metadataSource = new ManualGrpcSecurityMetadataSource();

        // Configure method security similar to your interceptor
        metadataSource.setDefault(AccessPredicate.authenticated());

//        // Service-level security
//        metadataSource.put("com.technonext.ridesharing.RideService/*", AccessPredicate.hasRole("ROLE_RIDER"));
//
//        // Method-level security
//        metadataSource.put(
//            "com.technonext.ridesharing.DriverService/UpdateLocation", AccessPredicate.hasRole("ROLE_DRIVER"));

        return metadataSource;
    }
}