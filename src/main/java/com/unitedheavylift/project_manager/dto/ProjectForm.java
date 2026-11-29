package com.unitedheavylift.project_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Input of the "New project" form. Holds only the fields the user may enter;
 * creator, creation date and status are set by the server.
 */
public class ProjectForm {

    @NotBlank(message = "Please enter a title.")
    @Size(max = 100, message = "The title must not be longer than 100 characters.")
    @Pattern(regexp = "[^\\\\/:*?\"<>|]*",
             message = "The title must not contain any of these characters: \\ / : * ? \" < > |")
    @Pattern(regexp = "(.*[^.])?",
             message = "The title must not end with a dot.")
    private String title;

    @NotBlank(message = "Please enter a description.")
    @Size(max = 500, message = "The description must not be longer than 500 characters.")
    private String description;

    @NotNull(message = "Please select a customer.")
    private Integer customerId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = (title == null) ? null : title.strip();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

}
