package com.unitedheavylift.project_manager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Task within a project. Each task has a creator, a responsible user
 * and optionally an assigned user (all project members).
 */
@Entity
@Table(name ="task")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    private String description;

    // "open", "in_progress", "awaiting_review" or "done" (String for now, enum later)
    private String taskStatus;

    private LocalDate dueDate;

    private LocalDateTime creationDate;

    // LAZY: the project is only loaded when explicitly requested (JOIN FETCH)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    // User who created the task
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private AppUser createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsible")
    private AppUser responsible;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private AppUser assignedTo;

    /** Required by JPA. Not intended for use in application code. */
    protected Task() {
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getTaskStatus() {
        return taskStatus;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public Project getProject() {
        return project;
    }

    public AppUser getCreatedBy() {
        return createdBy;
    }

    public AppUser getResponsible() {
        return responsible;
    }

    public AppUser getAssignedTo() {
        return assignedTo;
    }

    /**
     * Central overdue rule, shared by the entity and the task overview rows.
     * A task is overdue if it has a due date before today and is not done.
     * A task due today is not overdue.
     *
     * @param dueDate    due date, may be null
     * @param taskStatus raw task status, e.g. "open"
     * @return true if the task is overdue
     */
    public static boolean isOverdue(LocalDate dueDate, String taskStatus) {
        return dueDate != null
                && dueDate.isBefore(LocalDate.now())
                && !"done".equals(taskStatus);
    }

    /**
     * Returns whether this task is overdue.
     *
     * @return true if this task is overdue
     * @see #isOverdue(LocalDate, String)
     */
    public boolean isOverdue() {
        return isOverdue(dueDate, taskStatus);
    }

}