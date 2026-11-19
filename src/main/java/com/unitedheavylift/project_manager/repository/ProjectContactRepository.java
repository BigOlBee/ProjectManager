package com.unitedheavylift.project_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.unitedheavylift.project_manager.dto.ContactOverview;
import com.unitedheavylift.project_manager.model.ProjectContact;

/**
 * Data access for project contacts. Spring Data generates the implementation.
 */
public interface ProjectContactRepository extends JpaRepository<ProjectContact, Integer> {

        /**
     * Returns the customer contacts linked to a project, ordered by name.
     *
     * @param projectId id of the project
     * @return contact rows, never null
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.ContactOverview(
                       c.firstName, c.lastName, c.email, c.phone)
            from ProjectContact pc
            join pc.contact c
            where pc.project.id = :projectId
            order by c.lastName, c.firstName
            """)
    List<ContactOverview> findContactOverviews(@Param("projectId") Integer projectId);
}