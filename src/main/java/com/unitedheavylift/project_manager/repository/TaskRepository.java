package com.unitedheavylift.project_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitedheavylift.project_manager.model.Task;

/**
 * Data access for tasks. Spring Data generates the implementation.
 */
public interface TaskRepository extends JpaRepository<Task, Integer> {
}