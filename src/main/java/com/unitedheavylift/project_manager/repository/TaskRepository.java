package com.unitedheavylift.project_manager.repository;

import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.unitedheavylift.project_manager.model.Task;
import com.unitedheavylift.project_manager.dto.TaskOverview;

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

    /**
     * Loads the tasks assigned to the given user as ready-to-display rows
     * (a single query). Tasks of archived projects are excluded.
     *
     * @param userId ID of the assignee
     * @return the tasks, sorted by due date (tasks without due date last),
     *         then by title
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.TaskOverview(
                       t.id, t.title, p.title, t.taskStatus, t.dueDate,
                       u.firstName, u.lastName)
            from Task t
            join t.project p
            join t.createdBy u
            where t.assignedTo.id = :userId
              and p.projectStatus <> 'archived'
            order by t.dueDate asc nulls last, t.title
            """)
    List<TaskOverview> findAssignedOverviews(@Param("userId") Integer userId);

    /**
     * Loads the tasks the given user is responsible for as ready-to-display
     * rows (a single query). Tasks of archived projects are excluded.
     *
     * @param userId ID of the responsible user
     * @return the tasks, sorted by due date (tasks without due date last),
     *         then by title
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.TaskOverview(
                       t.id, t.title, p.title, t.taskStatus, t.dueDate,
                       u.firstName, u.lastName)
            from Task t
            join t.project p
            join t.createdBy u
            where t.responsible.id = :userId
              and p.projectStatus <> 'archived'
            order by t.dueDate asc nulls last, t.title
            """)
    List<TaskOverview> findResponsibleOverviews(@Param("userId") Integer userId);

    /**
     * Returns all tasks of a project for the project page,
     * ordered by due date (tasks without due date last) and title.
     *
     * @param projectId id of the project
     * @return task rows, never null
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.TaskOverview(
                       t.id, t.title, p.title, t.taskStatus, t.dueDate,
                       u.firstName, u.lastName)
            from Task t
            join t.project p
            join t.createdBy u
            where p.id = :projectId
            order by t.dueDate asc nulls last, t.title
            """)
    List<TaskOverview> findProjectOverviews(@Param("projectId") Integer projectId);

    /**
     * Loads a task with its project, creator, responsible user and
     * (optional) assignee in a single query, for the task page.
     *
     * @param taskId id of the task
     * @return the task, or empty if it does not exist
     */
    @Query("""
            select t
            from Task t
            join fetch t.project
            join fetch t.createdBy
            join fetch t.responsible
            left join fetch t.assignedTo
            where t.id = :taskId
            """)
    Optional<Task> findByIdWithDetails(@Param("taskId") Integer taskId);
}