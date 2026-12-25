
package com.stockpilot.backend.config;

import com.stockpilot.backend.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/auth/**").permitAll()

                        // Product permissions
                        .requestMatchers(
                                org.springframework.http.HttpMethod.GET,
                                "/api/products/**"
                        ).hasAnyRole("ADMIN", "STAFF")

                        .requestMatchers("/api/products/**").hasRole("ADMIN")

                        // Category permissions
                        .requestMatchers(
                                org.springframework.http.HttpMethod.GET,
                                "/api/categories/**"
                        ).hasAnyRole("ADMIN", "STAFF")

                        .requestMatchers("/api/categories/**").hasRole("ADMIN")

                        // Supplier permissions
                        .requestMatchers("/api/suppliers/**").hasRole("ADMIN")

                        // Customer permissions
                        .requestMatchers("/api/customers/**")
                        .hasAnyRole("ADMIN", "STAFF")

                        .requestMatchers("/api/purchase-orders/**").hasRole("ADMIN")

                        .requestMatchers("/api/sales-orders/**")
                        .hasAnyRole("ADMIN", "STAFF")

                        .requestMatchers("/api/stock-movements/**")
                        .hasAnyRole("ADMIN", "STAFF")

                        .requestMatchers("/api/inventory/**")
                        .hasAnyRole("ADMIN", "STAFF")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }
}
