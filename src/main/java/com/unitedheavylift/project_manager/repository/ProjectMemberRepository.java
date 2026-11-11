package com.unitedheavylift.project_manager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitedheavylift.project_manager.model.ProjectMember;

/**
 * Data access for project memberships. Spring Data generates the implementation.
 */
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Integer> {

    /**
     * Looks up the membership of a user in a project.
     *
     * @param projectId id of the project
     * @param userId    id of the user
     * @return the membership, or an empty Optional if the user is not a member
     */
    Optional<ProjectMember> findByProjectIdAndUserId(Integer projectId, Integer userId);

}