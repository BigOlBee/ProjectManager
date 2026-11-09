package com.unitedheavylift.project_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitedheavylift.project_manager.model.ProjectMember;

/**
 * Data access for project memberships. Spring Data generates the implementation.
 */
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Integer> {
}