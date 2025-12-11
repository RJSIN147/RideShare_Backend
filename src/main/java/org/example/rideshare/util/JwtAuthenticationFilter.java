package org.example.rideshare.util;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

// JWT filter
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String authHeader = request.getHeader(AUTH_HEADER);
        TokenInfo tokenInfo = extractToken(authHeader);

        if (tokenInfo != null && needsAuth()) {
            setSecurityContext(request, tokenInfo);
        }

        chain.doFilter(request, response);
    }

    private TokenInfo extractToken(String header) {
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }

        String token = header.substring(BEARER_PREFIX.length());
        try {
            String username = jwtUtil.extractUsername(token);
            String role = jwtUtil.extractRole(token);
            return new TokenInfo(token, username, role);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean needsAuth() {
        return SecurityContextHolder.getContext().getAuthentication() == null;
    }

    private void setSecurityContext(HttpServletRequest request, TokenInfo tokenInfo) {
        if (jwtUtil.validateToken(tokenInfo.token, tokenInfo.username)) {
            UsernamePasswordAuthenticationToken authToken = createAuthToken(
                    tokenInfo.username, tokenInfo.role, request);
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }
    }

    private UsernamePasswordAuthenticationToken createAuthToken(
            String username, String role, HttpServletRequest request) {
        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority(role));
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                username, null, authorities);
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        return authToken;
    }

    private static class TokenInfo {
        final String token;
        final String username;
        final String role;

        TokenInfo(String token, String username, String role) {
            this.token = token;
            this.username = username;
            this.role = role;
        }
    }
}

