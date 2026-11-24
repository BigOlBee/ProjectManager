package com.unitedheavylift.project_manager.dto;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.util.NameFormatter;

/**
 * One row of the member list on the project page.
 */
public record MemberOverview(String firstName,
                             String lastName,
                             String memberRole,
                             String userStatus) {

    /**
     * Returns the name to display (first name is optional).
     */
    public String displayName() {
        return NameFormatter.fullName(firstName, lastName);
    }

    /**
     * Returns whether the member is inactive.
     *
     * @return true if the member is inactive
     * @see AppUser#isInactive(String)
     */
    public boolean isInactive() {
        return AppUser.isInactive(userStatus);
    }

}
