package com.unitedheavylift.project_manager.security;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.model.Project;
import com.unitedheavylift.project_manager.model.ProjectMember;
import com.unitedheavylift.project_manager.repository.ProjectMemberRepository;


/**
 * Central place for all permission checks. Evaluates the user role,
 * the role within a project and the project status. Every method only
 * answers a question (true / false); it never changes data.
 */
@Service
public class PermissionService {

    private final ProjectMemberRepository projectMemberRepository;

    public PermissionService(ProjectMemberRepository projectMemberRepository) {
        this.projectMemberRepository = projectMemberRepository;
    }

    /**
     * @param user the user to check
     * @return true if the user has the global role "admin"
     */
    public boolean isAdmin(AppUser user) {
        return "admin".equals(user.getUserRole());
    }

    /**
     * Looks up the role of a user within a project.
     *
     * @param user    the user
     * @param project the project
     * @return "lead", "contributor" or "guest", or an empty Optional
     *         if the user is not a member of the project
     */
    public Optional<String> findMemberRole(AppUser user, Project project) {

        return projectMemberRepository
                .findByProjectIdAndUserId(project.getId(), user.getId())
                // Optional<ProjectMember> -> Optional<String>
                // (leeres Optional bleibt leer)
                .map(ProjectMember::getMemberRole);
    }

     /**
     * Admins can view every project; if the user is no admin
     * their role in the project is returned.
     *
     * @param user    the user
     * @param project the project
     * @return true if the user may view the project
     */
    public boolean canViewProject(AppUser user, Project project) {
        return isAdmin(user) || findMemberRole(user, project).isPresent();
    }

}
