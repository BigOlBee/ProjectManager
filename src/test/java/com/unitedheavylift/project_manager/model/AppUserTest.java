package com.unitedheavylift.project_manager.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for the inactive rule {@link AppUser#isInactive(String)}.
 */
class AppUserTest {

    @Test
    void isInactive_trueForInactiveStatus() {
        assertTrue(AppUser.isInactive("inactive"));
    }

    @Test
    void isInactive_falseForActiveStatus() {
        assertFalse(AppUser.isInactive("active"));
    }
}