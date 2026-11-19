package com.unitedheavylift.project_manager.dto;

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
     * Returns true if the user no longer belongs to the company.
     */
    public boolean isInactive() {
        // fester Text vorn → equals() wird nie auf null aufgerufen (wie bei isOverdue)
        return "inactive".equals(userStatus);
    }

}
