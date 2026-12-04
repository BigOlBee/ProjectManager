package com.unitedheavylift.project_manager.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration: every page requires a login,
 * custom login page, BCrypt password hashes.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http

            .authorizeHttpRequests(auth -> auth
                // Static files hold no user data and must also load on the login page
                .requestMatchers("/css/**", "/fonts/**", "/images/**").permitAll()
                // Same rule as PermissionService.canViewCustomerList(): keeps both in sync
                .requestMatchers("/customers/**").hasAnyRole("ADMIN", "USER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/")   // after login: saved request if any, otherwise start page
                .permitAll()
            )
            // Logout itself is active by default; permitAll() is needed so that
            // the redirect target "/login?logout" is reachable after logging out
            .logout(logout -> logout
                .permitAll()
            );
        return http.build();
    }
}