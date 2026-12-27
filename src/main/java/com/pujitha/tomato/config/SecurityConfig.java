package com.pujitha.tomato.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                        )
                        .accessDeniedHandler((request, response, ex) ->
                                response.setStatus(HttpStatus.FORBIDDEN.value())
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/payments/webhook",
                                "/api/eval/**",
                                "/actuator/health"
                        ).permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/orders")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/orders/*/status")
                        .hasAnyRole("RESTAURANT", "RIDER", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/orders/**")
                        .hasAnyRole("CUSTOMER", "RESTAURANT", "RIDER", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/dispatch/**")
                        .hasAnyRole("RESTAURANT", "ADMIN")

                        .requestMatchers("/api/riders/*/offers/**")
                        .hasAnyRole("RIDER", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/riders/**")
                        .hasAnyRole("RIDER", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/riders/**")
                        .hasAnyRole("CUSTOMER", "RESTAURANT", "RIDER", "ADMIN")

                        // Customer AI Support API
                        .requestMatchers(HttpMethod.POST, "/api/support/ask")
                        .hasAnyRole("CUSTOMER", "ADMIN")

                        .anyRequest().hasRole("ADMIN")
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}