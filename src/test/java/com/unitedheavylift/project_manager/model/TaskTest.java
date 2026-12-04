package com.unitedheavylift.project_manager.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for the overdue rule {@link Task#isOverdue(LocalDate, String)}.
 * Dates are relative to today so the tests stay valid on any day.
 */
class TaskTest {

    private static final String OPEN_STATUS = "open";

    @Test
    void isOverdue_falseWithoutDueDate() {
        assertFalse(Task.isOverdue(null, OPEN_STATUS));
    }

    @Test
    void isOverdue_trueForOpenTaskDueYesterday() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        assertTrue(Task.isOverdue(yesterday, OPEN_STATUS));
    }

    @Test
    void isOverdue_falseForTaskDueToday() {
        assertFalse(Task.isOverdue(LocalDate.now(), OPEN_STATUS));
    }

    @Test
    void isOverdue_falseForTaskDueTomorrow() {
        assertFalse(Task.isOverdue(LocalDate.now().plusDays(1), OPEN_STATUS));
    }

    @Test
    void isOverdue_falseForDoneTaskDueYesterday() {
        assertFalse(Task.isOverdue(LocalDate.now().minusDays(1), "done"));
    }
}