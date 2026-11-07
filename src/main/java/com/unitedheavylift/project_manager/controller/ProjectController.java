package com.unitedheavylift.project_manager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.unitedheavylift.project_manager.repository.ProjectRepository;

/**
 * Displays the project list.
 */
@Controller
public class ProjectController {

    private final ProjectRepository projectRepository;

    public ProjectController(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @GetMapping("/projects")
    public String showProjectList(Model model) {
        model.addAttribute("projects", projectRepository.findAllWithCustomer());
        return "projects";
    }
}