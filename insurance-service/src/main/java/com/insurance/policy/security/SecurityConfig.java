package com.insurance.policy.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Role-based authorization (RBAC):
 *  - CUSTOMER can view their own policies
 *  - AGENT can create/update policies
 *  - ADMIN has full access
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
                    .antMatchers(org.springframework.http.HttpMethod.POST, "/api/policies/**")
                        .hasAnyRole("AGENT", "ADMIN")
                    .antMatchers(org.springframework.http.HttpMethod.PUT, "/api/policies/**")
                        .hasAnyRole("AGENT", "ADMIN")
                    .antMatchers(org.springframework.http.HttpMethod.DELETE, "/api/policies/**")
                        .hasRole("ADMIN")
                    .antMatchers(org.springframework.http.HttpMethod.GET, "/api/policies/**")
                        .hasAnyRole("CUSTOMER", "AGENT", "ADMIN")
                    .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
