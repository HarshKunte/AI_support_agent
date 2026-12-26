package com.trustdesk.config;

import com.trustdesk.security
        .ApiTokenAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation
        .web.builders.HttpSecurity;

import org.springframework.security.config.annotation
        .web.configuration.EnableWebSecurity;

import org.springframework.security.config.annotation
        .web.configurers.AbstractHttpConfigurer;

import org.springframework.security.config.http
        .SessionCreationPolicy;

import org.springframework.security.web
        .SecurityFilterChain;

import org.springframework.security.web.authentication
        .UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,

            @Value("${trustdesk.security.api-token}")
            String apiToken

    ) throws Exception {

        ApiTokenAuthenticationFilter tokenFilter =
                new ApiTokenAuthenticationFilter(
                        apiToken
                );

        http.csrf(AbstractHttpConfigurer::disable)
                .formLogin(
                        AbstractHttpConfigurer::disable
                )
                .httpBasic(
                        AbstractHttpConfigurer::disable
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/actuator/health"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions ->
                        exceptions.authenticationEntryPoint(
                                (request, response, exception) -> {

                                    response.setStatus(
                                            HttpServletResponse
                                                    .SC_UNAUTHORIZED
                                    );

                                    response.setContentType(
                                            "application/json"
                                    );

                                    response.setHeader(
                                            "WWW-Authenticate",
                                            "Bearer"
                                    );

                                    response.getWriter().write("""
                            {
                              "code": "UNAUTHORIZED",
                              "message": "Valid API token required"
                            }
                            """);
                                }
                        )
                )
                .addFilterBefore(
                        tokenFilter,
                        UsernamePasswordAuthenticationFilter.class
                );
        return http.build();
    }
}