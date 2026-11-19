package com.unitedheavylift.project_manager.util;

public class NameFormatter {

    private NameFormatter() {
    }

    /**
     * Returns "first last", or only "last" if there is no first name.
     *
     * @param firstName first name, may be null or blank
     * @param lastName  last name, never null
     * @return the display name
     */
    public static String fullName(String firstName, String lastName) {

        if (firstName == null || firstName.isBlank()) {
            return lastName;
        }

        return firstName + " " + lastName;
    }

}
