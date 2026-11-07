package com.unitedheavylift.project_manager.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.repository.AppUserRepository;

/**
 * Connects Spring Security to the app_user table: loads a user and
 * translates role and status into Spring Security's format.
 * The password itself is checked by Spring Security, not here.
 */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    public AppUserDetailsService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String enteredUsername) throws UsernameNotFoundException {

        // Usernames are always stored in lower case
        AppUser appUser = appUserRepository.findByUsername(enteredUsername.toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No user with username: " + enteredUsername));

        return User.withUsername(appUser.getUsername())
                .password(appUser.getPwHash())
                // "admin" -> ROLE_ADMIN, "user" -> ROLE_USER, "external" -> ROLE_EXTERNAL
                .roles(appUser.getUserRole().toUpperCase())
                // Inactive users are disabled (same error message as wrong password)
                .disabled(!"active".equals(appUser.getUserStatus()))
                .build();
    }
}