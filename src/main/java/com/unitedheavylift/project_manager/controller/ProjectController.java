package com.unitedheavylift.project_manager.controller;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.model.Project;
import com.unitedheavylift.project_manager.repository.DocumentRepository;
import com.unitedheavylift.project_manager.repository.ProjectContactRepository;
import com.unitedheavylift.project_manager.repository.ProjectMemberRepository;
import com.unitedheavylift.project_manager.repository.ProjectRepository;
import com.unitedheavylift.project_manager.repository.TaskRepository;
import com.unitedheavylift.project_manager.security.PermissionService;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;   
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handles the project detail page.
 */
@Controller
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final PermissionService permissionService;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectContactRepository projectContactRepository;
    private final TaskRepository taskRepository;
    private final DocumentRepository documentRepository;

    public ProjectController(ProjectRepository projectRepository,
                             PermissionService permissionService,
                             ProjectMemberRepository projectMemberRepository,
                             ProjectContactRepository projectContactRepository,
                             TaskRepository taskRepository,
                             DocumentRepository documentRepository) {
        this.projectRepository = projectRepository;
        this.permissionService = permissionService;
        this.projectMemberRepository = projectMemberRepository;
        this.projectContactRepository = projectContactRepository;
        this.taskRepository = taskRepository;
        this.documentRepository = documentRepository;
    }

    /**
     * Shows the detail page of a project.
     * Only admins and members of the project may view it.
     *
     * @param projectId   id of the project, taken from the URL
     * @param currentUser the logged-in user (provided by CurrentUserAdvice)
     * @param model       model for the template
     * @return            name of the template
     */
    @GetMapping("/projects/{projectId}")
    public String showProject(@PathVariable Integer projectId, @ModelAttribute(name = "currentUser", binding = false) AppUser currentUser, Model model) {
        
        Project project = projectRepository.findByIdWithCustomerAndCreator(projectId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        
        if (!permissionService.canViewProject(currentUser, project)) {
            throw new AccessDeniedException("Project " + projectId + " not visible for this user");
        }

        model.addAttribute("project", project);
        model.addAttribute("memberRows", projectMemberRepository.findMemberOverviews(projectId));
        model.addAttribute("contactRows", projectContactRepository.findContactOverviews(projectId));
        model.addAttribute("taskRows", taskRepository.findProjectOverviews(projectId));
        model.addAttribute("documentRows", documentRepository.findProjectOverviews(projectId));

        return "project-detail";  
    }
}
