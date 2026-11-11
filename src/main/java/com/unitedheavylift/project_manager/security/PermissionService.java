package com.unitedheavylift.project_manager.security;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.model.Project;
import com.unitedheavylift.project_manager.model.ProjectMember;
import com.unitedheavylift.project_manager.model.Task;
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


    // GLOBAL RULES ---------------------------------------------------------
    /**
     * @param user the user to check
     * @return true if the user has the global role "admin"
     */
    public boolean isAdmin(AppUser user) {
        return "admin".equals(user.getUserRole());
    }

    /**
     * Only users with the can_create flag may create projects. The
     * database guarantees that admins always have it and external users
     * never do (CHECK constraints).
     *
     * @param user the user
     * @return true if the user may create projects
     */
    public boolean canCreateProject(AppUser user) {
        return user.isCanCreate();
    }

    /**
     * The customer list (and customer pages) are hidden from external
     * users, regardless of their project roles.
     * <p>
     * The URLs are additionally locked in SecurityConfig
     * ("/customers/**"); keep both rules in sync.
     * 
     * @param user the user
     * @return true if the user may view customers
     */
    public boolean canViewCustomerList(AppUser user) {
        return !"external".equals(user.getUserRole());
    }


    // PROJECT RULES --------------------------------------------------------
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

    /**
     * @param project the project to check
     * @return true if the project has the status "archived"
     */
    public boolean isArchived(Project project) {
        return "archived".equals(project.getProjectStatus());
    }

    /**
     * Project data (description, status) may be edited by admins and
     * project leads. Not blocked for archived projects, because the
     * status must remain resettable; the form itself restricts access
     * to the status field in this case (see {@link #isArchived(Project)}).
     *
     * @param user    the user
     * @param project the project
     * @return true if the user may open the "Edit project" page
     */
    public boolean canEditProject(AppUser user, Project project) {

        if (isAdmin(user)) {
            return true;
        }

        return findMemberRole(user, project).orElse("").equals("lead");
    }

    /**
     * Tasks can never be created in archived projects. Admins and
     * project leads can always create tasks otherwise; contributors
     * only while the project is "in_progress".
     *
     * @param user    the user
     * @param project the project
     * @return true if the user may create a task in the project
     */
    public boolean canCreateTask(AppUser user, Project project) {

        if (isArchived(project)) {
            return false;
        }
        if (isAdmin(user)) {
            return true;
        }

        String role = findMemberRole(user, project).orElse("");

        return role.equals("lead")
                || (role.equals("contributor")
                    && "in_progress".equals(project.getProjectStatus()));
    }

    /**
     * Documents can never be uploaded to archived projects. Otherwise
     * admins, project leads and contributors may upload; guests may not.
     *
     * @param user    the user
     * @param project the project
     * @return true if the user may upload documents to the project
     */
    public boolean canUploadDocument(AppUser user, Project project) {

        if (isArchived(project)) {
            return false;
        }
        if (isAdmin(user)) {
            return true;
        }

        String role = findMemberRole(user, project).orElse("");

        return role.equals("lead") || role.equals("contributor");
    }


    // TASK RULES -----------------------------------------------------------
    private boolean isResponsible(AppUser user, Task task) {
        return task.getResponsible().getId().equals(user.getId());
    }

    private boolean isAssignee(AppUser user, Task task) {
        return task.getAssignedTo() != null
                && task.getAssignedTo().getId().equals(user.getId());
    }

    /**
     * The task status (up to "awaiting_review") may be changed by admins,
     * project leads, the responsible user and the assignee. Never in
     * archived projects.
     * <p>
     * The task must be loaded together with its project
     * (see {@code TaskRepository.findByIdWithProject}).
     *
     * @param user the user
     * @param task the task, loaded with its project
     * @return true if the user may change the task status
     */
    public boolean canChangeTaskStatus(AppUser user, Task task) {

        Project project = task.getProject();

        if (isArchived(project)) {
            return false;
        }
        if (isAdmin(user)) {
            return true;
        }
        if (isResponsible(user, task) || isAssignee(user, task)) {
            return true;
        }

        return findMemberRole(user, project).orElse("").equals("lead");
    }

    /**
     * Setting a task to "done" is reserved for admins, project leads and
     * the responsible user (the assignee can only request a review).
     * Never possible in archived projects.
     * <p>
     * The task must be loaded together with its project
     * (see {@code TaskRepository.findByIdWithProject}).
     *
     * @param user the user
     * @param task the task, loaded with its project
     * @return true if the user may set the task status to "done"
     */
    public boolean canSetTaskDone(AppUser user, Task task) {

        Project project = task.getProject();

        if (isArchived(project)) {
            return false;
        }
        if (isAdmin(user)) {
            return true;
        }
        if (isResponsible(user, task)) {
            return true;
        }

        return findMemberRole(user, project).orElse("").equals("lead");
    }
}
