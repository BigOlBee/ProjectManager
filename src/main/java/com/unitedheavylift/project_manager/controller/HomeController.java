package com.unitedheavylift.project_manager.controller;

import java.util.List;

import com.unitedheavylift.project_manager.dto.ProjectOverview;
import com.unitedheavylift.project_manager.security.PermissionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.repository.ProjectRepository;
import com.unitedheavylift.project_manager.repository.TaskRepository;

/**
 * Displays the personal start page with the user's projects and tasks.
 */
@Controller
public class HomeController {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final PermissionService permissionService;

    public HomeController(ProjectRepository projectRepository, TaskRepository taskRepository, PermissionService permissionService) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.permissionService = permissionService;
    }

    @GetMapping("/")
    public String showHome(
        @ModelAttribute(name = "currentUser", binding = false) AppUser currentUser, Model model) {

        List<ProjectOverview> projectRows;
        if (permissionService.isAdmin(currentUser)) {
            projectRows = projectRepository.findAllOverviews(currentUser.getId());
        } else {
            projectRows = projectRepository.findOverviewsForMember(currentUser.getId());
        }

        model.addAttribute("projectRows", projectRows);
        model.addAttribute("assignedTaskRows",
                taskRepository.findAssignedOverviews(currentUser.getId()));
        model.addAttribute("responsibleTaskRows",
                taskRepository.findResponsibleOverviews(currentUser.getId()));

        return "home";
    }

}
