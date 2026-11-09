package com.unitedheavylift.project_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitedheavylift.project_manager.model.Document;

/**
 * Data access for documents. Spring Data generates the implementation.
 */
public interface DocumentRepository extends JpaRepository<Document, Integer> {
}