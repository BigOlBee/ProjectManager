package com.unitedheavylift.project_manager.dto;

import java.time.LocalDate;
import com.unitedheavylift.project_manager.util.NameFormatter;

/**
 * The task list to be displayed on the start page.
 *
 * @param id               task ID (for the link to the task page)
 * @param title            task title
 * @param projectTitle     title of the project the task belongs to
 * @param taskStatus       task status, e.g. "awaiting_review"
 * @param dueDate          due date; {@code null} if none is set
 * @param creatorFirstName first name of the creator; may be {@code null}
 * @param creatorLastName  last name of the creator
 */
public record TaskOverview(Integer id,
                        String title,
                        String projectTitle,
                        String taskStatus,
                        LocalDate dueDate,
                        String creatorFirstName,
                        String creatorLastName) {

    /**
     * Returns the creator's display name, e.g. "Anna Schmidt", or only the
     * last name if no first name is stored.
     */
    public String creatorName() {
        return NameFormatter.fullName(creatorFirstName, creatorLastName);
    }

    /**
     * Returns whether the task is overdue: it has a due date that lies
     * before today and it is not done yet. A task due today is not overdue.
     */
    public boolean isOverdue() {

        return dueDate != null                          
                && dueDate.isBefore(LocalDate.now())    
                && !"done".equals(taskStatus);          
    }

}
