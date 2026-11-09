package com.unitedheavylift.project_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.unitedheavylift.project_manager.model.Contact;

/**
 * Data access for customer contacts. Spring Data generates the implementation.
 */
public interface ContactRepository extends JpaRepository<Contact, Integer> {
}