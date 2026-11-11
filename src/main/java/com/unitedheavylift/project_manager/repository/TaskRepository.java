package com.unitedheavylift.project_manager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.unitedheavylift.project_manager.model.Task;

/**
 * Data access for tasks. Spring Data generates the implementation.
 */
public interface TaskRepository extends JpaRepository<Task, Integer> {

    /**
     * Loads a task together with its project in a single query.
     * Required for permission checks, which read the project status.
     *
     * @param id the task id
     * @return the task with its project, or an empty Optional
     */
    @Query("select t from Task t join fetch t.project where t.id = :id")
    Optional<Task> findByIdWithProject(@Param("id") Integer id);

}