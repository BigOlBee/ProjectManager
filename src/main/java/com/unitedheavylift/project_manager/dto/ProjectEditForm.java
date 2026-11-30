package com.unitedheavylift.project_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form object for editing an existing project.
 * Contains only the fields a user may change; title, customer, creator
 * and creation date are deliberately missing (protection against mass assignment).
 */
public class ProjectEditForm {

    @NotBlank(message = "Please enter a description.")
    @Size(max = 500, message = "The description must not be longer than 500 characters.")
    private String description;

    @NotBlank(message = "Please select a status.")
    private String projectStatus;

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getProjectStatus() {
        return projectStatus;
    }
    public void setProjectStatus(String projectStatus) {
        this.projectStatus = projectStatus;
    }

}
