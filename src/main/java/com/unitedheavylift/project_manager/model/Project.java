package com.unitedheavylift.project_manager.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.List;

/**
 * Transport project for a customer. The title is also used as the
 * name of the project folder in the document storage.
 */
@Entity
@Table(name = "project")
public class Project {

    /**
     * All valid values of {@code project_status}, in display order.
     * Must match the CHECK constraint on {@code project.project_status} in schema.sql.
     */
    public static final List<String> STATUSES =
            List.of("planned", "in_progress", "completed", "archived");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    private String description;

    private String basePath;

    private LocalDateTime creationDate;

    private String projectStatus;

    // LAZY: the customer is only loaded when explicitly requested (JOIN FETCH)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // LAZY: the creator is only loaded when explicitly requested (JOIN FETCH)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private AppUser createdBy;

    /** Required by JPA. Not intended for use in application code. */
    protected Project() {
    }

    /**
     * Creates a new project with status "planned".
     * The folder path is derived from the title.
     *
     * @param title       project title (already validated, becomes the folder name)
     * @param description project description
     * @param customer    customer of the project
     * @param createdBy   user who creates the project
     */
    public Project(String title, String description, Customer customer, AppUser createdBy) {
        this.title = title;
        this.description = description;
        this.customer = customer;
        this.createdBy = createdBy;

        this.basePath = basePathFor(title);

        this.creationDate = LocalDateTime.now();

        this.projectStatus = "planned";
    }

    /**
     * Returns the folder path of a project relative to documents.root.
     *
     * @param title the project title
     * @return the path, e.g. "projects/Blade Storage" (no "/" at the edges)
     */
    public static String basePathFor(String title) {
        return "projects/" + title;
    }

    /**
     * Returns whether the project is archived. Single source of this rule;
     * PermissionService delegates to it.
     */
    public boolean isArchived() {
        return "archived".equals(projectStatus);
    }

    /**
     * Applies the editable data from the edit form.
     * For archived projects only the status is changeable;
     * resetting it never overwrites its description.
     */
    public void updateDetails(String newDescription, String newProjectStatus) {
        if (!isArchived()) {
            this.description = newDescription;
        }
        this.projectStatus = newProjectStatus;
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

    public String getBasePath() {
        return basePath;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public String getProjectStatus() {
        return projectStatus;
    }

    public Customer getCustomer() {
        return customer;
    }

    public AppUser getCreatedBy() {
        return createdBy;
    }
}