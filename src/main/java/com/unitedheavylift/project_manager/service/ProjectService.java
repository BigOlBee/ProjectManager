package com.unitedheavylift.project_manager.service;

import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.model.Customer;
import com.unitedheavylift.project_manager.model.Project;
import com.unitedheavylift.project_manager.model.ProjectMember;
import com.unitedheavylift.project_manager.repository.CustomerRepository;
import com.unitedheavylift.project_manager.repository.ProjectMemberRepository;
import com.unitedheavylift.project_manager.repository.ProjectRepository;

/**
 * Business logic for projects that goes beyond reading data.
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final CustomerRepository customerRepository;
    private final DocumentStorageService documentStorageService;

    public ProjectService(ProjectRepository projectRepository, 
                          ProjectMemberRepository projectMemberRepository, 
                          CustomerRepository customerRepository,
                          DocumentStorageService documentStorageService) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.customerRepository = customerRepository;
        this.documentStorageService = documentStorageService;
    }

    /**
     * Creates a new project and makes its creator the project lead.
     * Both rows are saved in one transaction: either both or neither.
     *
     * @param title       validated project title
     * @param description validated description
     * @param customerId  id of an existing customer
     * @param creator     the logged-in user who creates the project
     * @return the saved project (with its new id)
     * @throws IllegalArgumentException if the customer does not exist
     * @throws IOException if the project folders cannot be created
     */
    @Transactional(rollbackFor = IOException.class) 
    public Project createProject(String title, String description, Integer customerId, AppUser creator) throws IOException {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new IllegalArgumentException("Unknown customer: " + customerId));

        Project project = projectRepository.save(new Project(title, description, customer, creator));

        projectMemberRepository.saveAndFlush(new ProjectMember(project, creator, "lead"));

        documentStorageService.createProjectFolders(project.getBasePath());

        return project;
    }

    @Transactional public void updateProject(Project project, String description, String projectStatus) {
        project.updateDetails(description, projectStatus);
        projectRepository.save(project);
    }
 }
