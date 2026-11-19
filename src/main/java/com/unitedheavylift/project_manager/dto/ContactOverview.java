package com.unitedheavylift.project_manager.dto;

import com.unitedheavylift.project_manager.util.NameFormatter;

/**
 * One customer contact on the project page.
 */
public record ContactOverview(String firstName,
                              String lastName,
                              String email,
                              String phone) {

    /**
     * Returns the name to display (first name is optional).
     */
    public String displayName() {
        return NameFormatter.fullName(firstName, lastName);
    }
}
