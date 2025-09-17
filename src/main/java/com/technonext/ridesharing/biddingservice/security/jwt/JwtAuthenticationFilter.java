package com.technonext.ridesharing.biddingservice.security.jwt;

import com.technonext.ridesharing.biddingservice.security.constants.SecurityConstants;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Log4j2
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenProvider jwtTokenProvider;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
        throws ServletException, IOException {
        String path = request.getRequestURI();

        // Use the centralized method from SecurityConstants to check if path is public
        if (SecurityConstants.isPublicUrl(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = getJwtFromRequest(request);
        if (StringUtils.hasText(jwt)) {
            try {
                validateAndAuthenticate(jwt);
            } catch (JwtException e) {
                handleJwtError(response, e);
                return;
            } catch (Exception e) {
                log.warn("Cannot set authentication: {}", e.getMessage());
            }
        }
        filterChain.doFilter(request, response);
    }

    private void validateAndAuthenticate(String jwt) {
        if (jwtTokenProvider.validateToken(jwt)) {
            String username = jwtTokenProvider.getUsernameFromToken(jwt);
            List<SimpleGrantedAuthority> authorities = jwtTokenProvider.getAuthorities(jwt);
            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                    username,
                    null,
                    authorities
                );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    }

    private void handleJwtError(HttpServletResponse response, JwtException e) throws IOException {
        log.warn("JWT Error: {}", e.getMessage());
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.getWriter().write("Invalid JWT token");
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    // The old shouldNotFilter method is removed as we now use SecurityConstants.isPublicUrl

    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }
}