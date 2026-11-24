package com.unitedheavylift.project_manager.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.unitedheavylift.project_manager.util.NameFormatter;

/**
 * User account of the application. Users are created via SQL;
 * passwords are stored as BCrypt hashes and reset by an admin.
 */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String username;

    private String pwHash;

    private String lastName;

    private String firstName;

    private String email;

    private String phone;

    // "admin", "user" or "external" (String for now, enum later)
    private String userRole;

    // "active" or "inactive"
    private String userStatus;

    private boolean canCreate;

    /** Required by JPA. Not intended for use in application code. */
    protected AppUser() {
    }

    public Integer getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPwHash() {
        return pwHash;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getUserRole() {
        return userRole;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public boolean isCanCreate() {
        return canCreate;
    }

    /**
     * Returns the name to display, e.g. "Anna Schmidt" or "Administrator".
     */
    public String getDisplayName() {
        return NameFormatter.fullName(firstName, lastName);
    }

    /**
     * Central rule for inactive users, shared by the entity and member overview rows.
     *
     * @param userStatus raw user status, e.g. "active"
     * @return true if the status marks the user as inactive
     */
    public static boolean isInactive(String userStatus) {
        return "inactive".equals(userStatus);
    }

    /**
     * Returns whether this user is inactive.
     *
     * @return true if this user is inactive
     * @see #isInactive(String)
     */
    public boolean isInactive() {
        return isInactive(userStatus);
    }
}