package com.unitedheavylift.project_manager.service;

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

    public ProjectService(ProjectRepository projectRepository, 
                          ProjectMemberRepository projectMemberRepository, 
                          CustomerRepository customerRepository) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.customerRepository = customerRepository;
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
     */
    @Transactional 
    public Project createProject(String title, String description, Integer customerId, AppUser creator) {
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new IllegalArgumentException("Unknown customer: " + customerId));

        Project project = projectRepository.save(new Project(title, description, customer, creator));

        projectMemberRepository.save(new ProjectMember(project, creator, "lead"));

        return project;
    }
}
