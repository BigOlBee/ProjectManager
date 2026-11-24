package com.unitedheavylift.project_manager.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.model.Task;
import com.unitedheavylift.project_manager.repository.TaskRepository;
import com.unitedheavylift.project_manager.security.PermissionService;

/**
 * Shows the detail page of a task.
 */
@Controller
public class TaskController {

    private final TaskRepository taskRepository;
    private final PermissionService permissionService;

    public TaskController(TaskRepository taskRepository, PermissionService permissionService) {
        this.taskRepository = taskRepository;
        this.permissionService = permissionService;
    }

    /**
     * Shows the detail page of a task.
     * Visible to everyone who may view the task's project.
     *
     * @param taskId      id of the task, taken from the URL
     * @param currentUser the logged-in user (provided by CurrentUserAdvice)
     * @param model       model for the template
     * @return            name of the template
     */
    @GetMapping("/tasks/{taskId}")
    public String showTask(@PathVariable Integer taskId, @ModelAttribute(name = "currentUser", binding = false) AppUser currentUser, Model model) {
        Task task = taskRepository.findByIdWithDetails(taskId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    
        if (!permissionService.canViewProject(currentUser, task.getProject())) {
            throw new AccessDeniedException("Task " + taskId + " not visible for this user");
        }

        model.addAttribute("task", task);

        return "task-detail";
    }
}
