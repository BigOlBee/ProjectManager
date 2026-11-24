package com.unitedheavylift.project_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.unitedheavylift.project_manager.model.Customer;

/**
 * Data access for customers.
 */
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

}
