package com.trustdesk.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.security.core.context
        .SecurityContextHolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

public class ApiTokenAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final byte[] expectedToken;

    public ApiTokenAuthenticationFilter(String apiToken) {

        if (apiToken == null || apiToken.isBlank()) {
            throw new IllegalArgumentException(
                    "TrustDesk API token must be configured"
            );
        }

        this.expectedToken = apiToken.getBytes(
                StandardCharsets.UTF_8
        );
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader != null
                && authorizationHeader.startsWith(
                BEARER_PREFIX
        )) {

            String providedToken =
                    authorizationHeader.substring(
                            BEARER_PREFIX.length()
                    );

            byte[] providedTokenBytes =
                    providedToken.getBytes(
                            StandardCharsets.UTF_8
                    );

            boolean validToken =
                    MessageDigest.isEqual(
                            expectedToken,
                            providedTokenBytes
                    );

            if (validToken
                    && SecurityContextHolder
                    .getContext()
                    .getAuthentication() == null) {

                var authentication =
                        new UsernamePasswordAuthenticationToken(
                                "demo-support-agent",
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_SUPPORT_AGENT"
                                        )
                                )
                        );

                var context =
                        SecurityContextHolder
                                .createEmptyContext();

                context.setAuthentication(
                        authentication
                );

                SecurityContextHolder.setContext(
                        context
                );
            }
        }

        filterChain.doFilter(request, response);
    }
}
