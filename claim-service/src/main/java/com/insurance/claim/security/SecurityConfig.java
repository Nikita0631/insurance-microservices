package com.insurance.claim.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * RBAC: CUSTOMER can file/view their own claims; AGENT/ADMIN can review,
 * approve or reject; ADMIN can delete.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .antMatchers("/actuator/health").permitAll()
                    .antMatchers(HttpMethod.POST, "/api/claims/**")
                        .hasAnyRole("CUSTOMER", "AGENT", "ADMIN")
                    .antMatchers(HttpMethod.PUT, "/api/claims/**")
                        .hasAnyRole("AGENT", "ADMIN")
                    .antMatchers(HttpMethod.DELETE, "/api/claims/**")
                        .hasRole("ADMIN")
                    .antMatchers(HttpMethod.GET, "/api/claims/**")
                        .hasAnyRole("CUSTOMER", "AGENT", "ADMIN")
                    .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
