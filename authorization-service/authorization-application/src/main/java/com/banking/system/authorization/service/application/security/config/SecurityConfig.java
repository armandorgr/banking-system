package com.banking.system.authorization.service.application.security.config;

import com.banking.systema.common.security.BaseSecurityConfig;
import com.banking.systema.common.security.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration.
 *
 * <ul>
 *   <li>Stateless session (JWT-based).</li>
 *   <li>CSRF disabled (REST API).</li>
 *   <li>Public endpoints: /api/v1/auth/**, /.well-known/jwks.json, actuator/health.</li>
 *   <li>All other endpoints require authentication.</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig extends BaseSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        return buildSecurityFilterChain(http, jwtAuthenticationFilter);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Override
    protected void configureHttpSecurity(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                // Public auth endpoints
                .requestMatchers(HttpMethod.POST,
                        "/api/v1/auth/register",
                        "/api/v1/auth/login",
                        "/api/v1/auth/refresh").permitAll()
                // JWKS endpoint for resource servers to retrieve the public key
                .requestMatchers(HttpMethod.GET, "/.well-known/jwks.json").permitAll()
                // Actuator health
                .requestMatchers("/actuator/health").permitAll()
                // All other requests must be authenticated
                .anyRequest().authenticated()
        );
    }
}
