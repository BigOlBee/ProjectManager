package com.unitedheavylift.project_manager.controller;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.model.Document;
import com.unitedheavylift.project_manager.model.Project;
import com.unitedheavylift.project_manager.repository.DocumentRepository;
import com.unitedheavylift.project_manager.repository.ProjectRepository;
import com.unitedheavylift.project_manager.security.PermissionService;
import com.unitedheavylift.project_manager.service.DocumentService;
import com.unitedheavylift.project_manager.service.DocumentStorageService;

/**
 * Handles the "Upload document" form of a project.
 */
@Controller
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    /** Same limit as the column document.file_name (VARCHAR(255)). */
    private static final int MAX_FILE_NAME_LENGTH = 255;

    private final ProjectRepository projectRepository;
    private final DocumentRepository documentRepository;
    private final PermissionService permissionService;
    private final DocumentService documentService;
    private final DocumentStorageService documentStorageService;
    private final String maxFileSize;

    public DocumentController(ProjectRepository projectRepository,
                              DocumentRepository documentRepository,
                              PermissionService permissionService,
                              DocumentService documentService,
                              DocumentStorageService documentStorageService,
                              @Value("${spring.servlet.multipart.max-file-size}") String maxFileSize) {
        this.projectRepository = projectRepository;
        this.documentRepository = documentRepository;
        this.permissionService = permissionService;
        this.documentService = documentService;
        this.documentStorageService = documentStorageService;
        this.maxFileSize = maxFileSize;
    }

    /**
     * Shows the empty upload form. Only users who may upload documents
     * to this project can open it (never in archived projects).
     * 
     * @param projectId     id of the project, taken from the URL
     * @param currentUser   the logged-in user (provided by CurrentUserAdvice)
     * @param model         model for the template
     * @return              name of the template
     */
    @GetMapping("/projects/{projectId}/documents/new")
    public String showUploadForm(@PathVariable Integer projectId, 
                                 @ModelAttribute(name = "currentUser", binding = false)
                                 AppUser currentUser, Model model) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!permissionService.canUploadDocument(currentUser, project)) {
            throw new AccessDeniedException("Upload not allowed for project " + projectId);
        }

        model.addAttribute("project", project);
        model.addAttribute("categoryOptions", Document.CATEGORIES);
        model.addAttribute("maxFileSize", maxFileSize);
        return "document-form";
    }

    /**
     * Recieves the upload form. On errors the user is sent back to the
     * form with a flash message (a file input cannot be pre-filled, so 
     * rebuilding the form would only keep the category).
     * 
     * @param projectId             id of the project, taken from the URL
     * @param category              selected category (may be missing in manipulated request)
     * @param file                  the uploaded file (may be missing in manipulated request)
     * @param currentUser           the logged-in user (provided by CurrentUserAdvice)
     * @param redirectAttributes    flash messages for the next page
     * @return redirect to the project page on success, otherwise back to the form
     */
    @PostMapping("/projects/{projectId}/documents/new")
    public String uploadDocument(@PathVariable Integer projectId, 
                                 @RequestParam(required = false) String category,
                                 @RequestParam(name = "file", required = false) MultipartFile file,
                                 @ModelAttribute(name = "currentUser", binding = false) AppUser currentUser,
                                 RedirectAttributes redirectAttributes) {

        Project project = findProjectForUpload(projectId, currentUser);
        String backToForm = "redirect:/projects/" + projectId + "/documents/new";

        if (file == null || file.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a file.");
            return backToForm;
        }

        if (category == null || !Document.CATEGORIES.contains(category)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid category.");
            return backToForm;
        }

        String fileName;

        try {
            fileName = documentStorageService.cleanFileName(file.getOriginalFilename());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "The file name is not valid.");
            return backToForm;
        }

        if (fileName.length() > MAX_FILE_NAME_LENGTH) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "The file name must not be longer than " + MAX_FILE_NAME_LENGTH + " characters.");
            return backToForm;
        }

        // Windows does not distinguish upper/lower case, so neither does this check
        if (documentRepository.existsByProjectIdAndFileNameIgnoreCase(projectId, fileName)) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "A document named \"" + fileName + "\" already exists in this project.");
            return backToForm;
        }

        try {
            documentService.uploadDocument(project, fileName, category, file, currentUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Document \"" + fileName + "\" was uploaded.");
            return "redirect:/projects/" + projectId;

        } catch (FileAlreadyExistsException e) {
            // File without database row (manual copy, leftover from tests): a cleanup case
            redirectAttributes.addFlashAttribute("errorMessage",
                    "A file with this name already exists in the document storage. "
                    + "Please contact an administrator.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "The file name is not valid.");

        } catch (IOException e) {
            log.error("Could not store document '{}' in project {}", fileName, projectId, e);
            redirectAttributes.addFlashAttribute("errorMessage",
                    "The document could not be saved. Please try again later or contact an administrator.");
        }

        return backToForm;
    }
    
    /**
     * Loads the project and checks the upload permission (user by GET and POST).
     * 
     * @throws ResponseStatusException  404 if the project does not exist
     * @throws AccessDeniedException    403 if the user may not upload to this project
     */
    private Project findProjectForUpload(Integer projectId, AppUser currentUser) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        
                if (!permissionService.canUploadDocument(currentUser, project)) {
                    throw new AccessDeniedException("Upload not allowed for project " + projectId);
                }
                return project;
    }

}
