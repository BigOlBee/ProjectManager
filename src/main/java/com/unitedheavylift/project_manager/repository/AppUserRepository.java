package com.unitedheavylift.project_manager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitedheavylift.project_manager.model.AppUser;

/**
 * Data access for user accounts.
 */
public interface AppUserRepository extends JpaRepository<AppUser, Integer> {

    /**
     * Looks up a user by username. Usernames are stored in lower case.
     *
     * @param username the username in lower case
     * @return the user, or an empty Optional if none exists
     */
    Optional<AppUser> findByUsername(String username);
}