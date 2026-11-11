package com.unitedheavylift.project_manager.controller;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.repository.AppUserRepository;

/**
 * Adds the logged-in user ("currentUser") to the model of every page,
 * so that controllers and templates can pass it to the PermissionService.
 */
@ControllerAdvice
public class CurrentUserAdvice {

    private final AppUserRepository appUserRepository;

    public CurrentUserAdvice(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    /**
     * @param principal the logged-in user as known to Spring Security,
     *                  or null if nobody is logged in (e.g. login page)
     * @return the matching AppUser, or null if nobody is logged in
     */
    @ModelAttribute("currentUser")
    public AppUser currentUser(Principal principal) {

        if (principal == null) {
            return null;
        }

        return appUserRepository.findByUsername(principal.getName()).orElse(null);
    }

}
