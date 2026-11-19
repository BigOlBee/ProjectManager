package com.unitedheavylift.project_manager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.unitedheavylift.project_manager.dto.MemberOverview;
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

    /**
     * Returns the members of a project for the project page,
     * ordered by role (lead, contributor, guest) and then by name.
     *
     * @param projectId id of the project
     * @return member rows, never null
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.MemberOverview(
                       u.firstName, u.lastName, pm.memberRole, u.userStatus)
            from ProjectMember pm
            join pm.user u
            where pm.project.id = :projectId
            order by case pm.memberRole
                         when 'lead' then 1
                         when 'contributor' then 2
                         else 3
                     end,
                     u.lastName, u.firstName
            """)
    List<MemberOverview> findMemberOverviews(@Param("projectId") Integer projectId);
}