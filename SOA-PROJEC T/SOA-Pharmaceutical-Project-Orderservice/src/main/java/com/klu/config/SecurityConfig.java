package com.klu.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.klu.security.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .securityContext(securityContext ->
                securityContext.requireExplicitSave(false)
            )

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // CUSTOMER can place orders
                .requestMatchers(
                    HttpMethod.POST,
                    "/orders"
                ).hasAuthority("ROLE_CUSTOMER")

                // PHARMACY can see all orders
                .requestMatchers(
                    HttpMethod.GET,
                    "/orders"
                ).hasAuthority("ROLE_PHARMACY")

                // CUSTOMER and PHARMACY can see their own orders
                .requestMatchers(
                    HttpMethod.GET,
                    "/orders/my-orders"
                ).hasAnyAuthority(
                    "ROLE_CUSTOMER",
                    "ROLE_PHARMACY"
                )

                .requestMatchers(
                    HttpMethod.PUT,
                    "/orders/*/status"
                ).hasAuthority("ROLE_PHARMACY")

                .requestMatchers(
                    HttpMethod.GET,
                    "/orders/*/tracking"
                ).hasAnyAuthority(
                    "ROLE_CUSTOMER",
                    "ROLE_PHARMACY"
                )

                .requestMatchers(
                    HttpMethod.POST,
                    "/payments"
                ).hasAuthority("ROLE_CUSTOMER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/payments/my-payments"
                ).hasAuthority("ROLE_CUSTOMER")

                .requestMatchers(
                    HttpMethod.GET,
                    "/payments/*"
                ).hasAuthority("ROLE_CUSTOMER")

                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}