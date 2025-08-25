package com.technonext.ridesharing.biddingservice.security.grpc;

import com.technonext.ridesharing.biddingservice.security.jwt.DriverUserDetails;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class JwtGrpcAuthenticationToken extends AbstractAuthenticationToken {

    private final DriverUserDetails principal;
    private final String token;

    public JwtGrpcAuthenticationToken(DriverUserDetails principal,
                                      Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        this.token = null; // Token not stored directly in this case
        setAuthenticated(true);
    }

    public JwtGrpcAuthenticationToken(DriverUserDetails principal,
                                      Collection<? extends GrantedAuthority> authorities,
                                      String token) {
        super(authorities);
        this.principal = principal;
        this.token = token;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return token;
    }

    @Override
    public DriverUserDetails getPrincipal() {
        return principal;
    }

}