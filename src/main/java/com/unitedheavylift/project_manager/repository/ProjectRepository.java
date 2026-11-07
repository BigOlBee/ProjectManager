package com.unitedheavylift.project_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.unitedheavylift.project_manager.model.Project;

/**
 * Data access for projects. Spring Data generates the implementation.
 */
public interface ProjectRepository extends JpaRepository<Project, Integer> {

    /**
     * Loads all projects together with their customers in a single query
     * (avoids the N+1 problem when displaying customer names).
     *
     * @return all projects, sorted by title
     */
    @Query("select p from Project p join fetch p.customer order by p.title")
    List<Project> findAllWithCustomer();
}