package com.unitedheavylift.project_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.unitedheavylift.project_manager.model.Project;

/**
 * Data access for projects. Spring Data generates the implementation.
 */
public interface ProjectRepository extends JpaRepository<Project, Integer> {

}