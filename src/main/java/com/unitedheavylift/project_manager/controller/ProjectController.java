package com.unitedheavylift.project_manager.controller;

import com.unitedheavylift.project_manager.ProjectManagerApplication;
import java.io.IOException;
import jakarta.validation.Valid;

import com.unitedheavylift.project_manager.dto.ProjectForm;
import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.model.Project;
import com.unitedheavylift.project_manager.repository.CustomerRepository;
import com.unitedheavylift.project_manager.repository.DocumentRepository;
import com.unitedheavylift.project_manager.repository.ProjectContactRepository;
import com.unitedheavylift.project_manager.repository.ProjectMemberRepository;
import com.unitedheavylift.project_manager.repository.ProjectRepository;
import com.unitedheavylift.project_manager.repository.TaskRepository;
import com.unitedheavylift.project_manager.security.PermissionService;
import com.unitedheavylift.project_manager.service.DocumentStorageService;
import com.unitedheavylift.project_manager.service.ProjectService;
import com.unitedheavylift.project_manager.dto.ProjectEditForm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;   
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Handles the project detail page and the "New project" form.
 */
@Controller
public class ProjectController {

    private static final Logger log = LoggerFactory.getLogger(ProjectController.class);

    private final ProjectManagerApplication projectManagerApplication;
    private final ProjectRepository projectRepository;
    private final PermissionService permissionService;
    private final ProjectMemberRepository projectMemberRepository;
    private final ProjectContactRepository projectContactRepository;
    private final TaskRepository taskRepository;
    private final DocumentRepository documentRepository;
    private final CustomerRepository customerRepository;
    private final ProjectService projectService;
    private final DocumentStorageService documentStorageService;

    public ProjectController(ProjectRepository projectRepository,
                             PermissionService permissionService,
                             ProjectMemberRepository projectMemberRepository,
                             ProjectContactRepository projectContactRepository,
                             TaskRepository taskRepository,
                             DocumentRepository documentRepository,
                             CustomerRepository customerRepository,
                             ProjectService projectService,
                             DocumentStorageService documentStorageService, 
                             ProjectManagerApplication projectManagerApplication) {
        this.projectRepository = projectRepository;
        this.permissionService = permissionService;
        this.projectMemberRepository = projectMemberRepository;
        this.projectContactRepository = projectContactRepository;
        this.taskRepository = taskRepository;
        this.documentRepository = documentRepository;
        this.customerRepository = customerRepository;
        this.projectService = projectService;
        this.documentStorageService = documentStorageService;
        this.projectManagerApplication = projectManagerApplication;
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
    public String showProject(@PathVariable Integer projectId, @ModelAttribute(name = "currentUser", binding = false) 
                                AppUser currentUser, Model model) {
        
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

    /**
     * Shows the empty "New project" form.
     * Only users who may create projects can open it.
     *
     * @param currentUser the logged-in user (provided by CurrentUserAdvice)
     * @param model       model for the template
     * @return            name of the template
     */
    @GetMapping("/projects/new")
    public String showNewProjectForm(@ModelAttribute(name = "currentUser", binding = false) AppUser currentUser, Model model) {
        if (!permissionService.canCreateProject(currentUser)) {
            throw new AccessDeniedException("User may not create projects");
        }

        model.addAttribute("projectForm", new ProjectForm());
        model.addAttribute("customerOptions", customerRepository.findAll(Sort.by("name")));

        return "project-form";
    }

    /**
     * Receives the submitted "New project" form and validates it.
     * On errors the form is shown again with messages.
     *
     * @param projectForm   the submitted form data
     * @param bindingResult validation errors of projectForm
     * @param currentUser   the logged-in user (provided by CurrentUserAdvice)
     * @param model         model for the template
     * @return              the form again on errors, otherwise a redirect
     */
    @PostMapping("/projects/new")
    public String createProject(@Valid @ModelAttribute("projectForm") ProjectForm projectForm, BindingResult bindingResult,
                                @ModelAttribute(name = "currentUser", binding = false) AppUser currentUser,
                                Model model, RedirectAttributes redirectAttributes) {
                                    if (!permissionService.canCreateProject(currentUser)) {
                                        throw new AccessDeniedException("User may not create projects");
                                    }
                                    // Only check database and file system if the title itself is valid
                                    if (!bindingResult.hasFieldErrors("title")) {
                                        String title = projectForm.getTitle();

                                        if (projectRepository.existsByTitleIgnoreCase(title)) {
                                            bindingResult.rejectValue("title", "title.taken", "A project with this title already exists.");
                                        } else if (documentStorageService.projectFolderExists(Project.basePathFor(title))) {
                                            bindingResult.rejectValue("title", "title.folderExists", 
                                                    "A folder with this title already exists on the server. Please contact an administrator.");
                                        }
                                    }

                                    if (!bindingResult.hasFieldErrors("customerId")
                                        && !customerRepository.existsById(projectForm.getCustomerId())) {
                                        bindingResult.rejectValue("customerId", "customer.unknown", "Please select a customer.");
                                        }


                                    if (bindingResult.hasErrors()) {
                                        return showFormAgain(model);                                                                
                                    }

                                    try {
                                        Project project = projectService.createProject(projectForm.getTitle(), 
                                                                projectForm.getDescription(), projectForm.getCustomerId(), currentUser);

                                        redirectAttributes.addFlashAttribute("successMessage", "Project \"" + project.getTitle() + "\" was created.");

                                        return "redirect:/projects/" + project.getId();

                                    } catch (IOException e) {
                                        log.error("Could not create the folders for project '{}'", projectForm.getTitle(), e);

                                        bindingResult.reject("folders.failed", "The project folders could not be created, so the project was not saved. " + 
                                                            "Please try again later or contact an administrator.");
                                        return showFormAgain(model);
                                    }
                                
                                }
                                
    private String showFormAgain(Model model) {
        model.addAttribute("customerOptions", customerRepository.findAll(Sort.by("name")));
        return "project-form";
    }

    /**
     * Adds the display data for the edit form to the model and returns the view name.
     * The form object itself is already in the model (GET: added manually, POST: via binding).
     */
    private String prepareEditForm(Project project, Model model) {
        model.addAttribute("project", project);
        model.addAttribute("statusOptions", Project.STATUSES);
        return "project-edit-form";
    }

    @GetMapping("/projects/{projectId}/edit")
    public String showEditProjectForm(@PathVariable Integer projectId,
                                      @ModelAttribute(name = "currentUser", binding = false) AppUser currentUser,
                                      Model model) {

                                        Project project = projectRepository.findByIdWithCustomerAndCreator(projectId)
                                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

                                            if (!permissionService.canEditProject(currentUser, project)) {
                                                throw new AccessDeniedException("Editing not allowed for project " + projectId);
                                            }

                                        ProjectEditForm projectEditForm = new ProjectEditForm();
                                        projectEditForm.setDescription(project.getDescription());
                                        projectEditForm.setProjectStatus(project.getProjectStatus());

                                        model.addAttribute("projectEditForm", projectEditForm);
                                        return prepareEditForm(project, model);
                                      }

    /**
     * Validates the edit form. For archived projects only the status is checked,
     * because the description cannot be changed there.
     */
    @PostMapping("/projects/{projectId}/edit") 
    public String updateProject(@PathVariable Integer projectId, 
                                @Valid @ModelAttribute ProjectEditForm projectEditForm,
                                BindingResult bindingResult,
                                @ModelAttribute (name = "currentUser", binding = false) AppUser currentUser,
                                Model model, RedirectAttributes redirectAttributes) {
        Project project = projectRepository.findByIdWithCustomerAndCreator(projectId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!permissionService.canEditProject(currentUser, project)) {
            throw new AccessDeniedException(("Editing not allowed for project " + projectId));
        }
        if (!bindingResult.hasFieldErrors("projectStatus") && !Project.STATUSES.contains(projectEditForm.getProjectStatus())) {
            bindingResult.rejectValue("projectStatus", "invalid", "Please select a valid status.");
        }   
        
        boolean hasRelevantErrors = permissionService.isArchived(project)
            ? bindingResult.hasFieldErrors("projectStatus")
            : bindingResult.hasErrors();
        
        if (hasRelevantErrors) {
            return prepareEditForm(project, model);
        }

        projectService.updateProject(project, 
                projectEditForm.getDescription(), 
                projectEditForm.getProjectStatus());

        redirectAttributes.addFlashAttribute("successMessage", "Project \"" + project.getTitle() + "\" was updated.");
        return "redirect:/projects/" + projectId;                           
    }


}
