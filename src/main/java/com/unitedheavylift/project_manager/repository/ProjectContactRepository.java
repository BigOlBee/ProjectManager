package com.unitedheavylift.project_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitedheavylift.project_manager.model.ProjectContact;

/**
 * Data access for project contacts. Spring Data generates the implementation.
 */
public interface ProjectContactRepository extends JpaRepository<ProjectContact, Integer> {
}