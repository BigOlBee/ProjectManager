package com.unitedheavylift.project_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.unitedheavylift.project_manager.dto.ProjectOverview;
import com.unitedheavylift.project_manager.model.Project;

/**
 * Data access for projects. Spring Data generates the implementation.
 */
public interface ProjectRepository extends JpaRepository<Project, Integer> {

    /**
     * Loads the projects the given user is a member of, together with the
     * customer name and the user's role, as ready-to-display rows
     * (a single query, no entities are loaded).
     *
     * @param userId ID of the user
     * @return one row per membership, sorted by project title
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.ProjectOverview(
                       p.id, p.title, p.projectStatus, c.name, pm.memberRole)
            from ProjectMember pm
            join pm.project p
            join p.customer c
            where pm.user.id = :userId
            order by p.title
            """)
    List<ProjectOverview> findOverviewsForMember(@Param("userId") Integer userId);

    /**
     * Loads all projects together with the customer name and the given
     * user's role, as ready-to-display rows (a single query). Intended for
     * admins, who see every project; the role is {@code null} for projects
     * the user is not a member of.
     *
     * @param userId ID of the user whose role is shown
     * @return one row per project, sorted by title
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.ProjectOverview(
                       p.id, p.title, p.projectStatus, c.name, pm.memberRole)
            from Project p
            join p.customer c
            left join ProjectMember pm
                   on pm.project = p and pm.user.id = :userId
            order by p.title
            """)
    List<ProjectOverview> findAllOverviews(@Param("userId") Integer userId);
}