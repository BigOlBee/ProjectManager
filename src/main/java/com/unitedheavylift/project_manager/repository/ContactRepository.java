package com.unitedheavylift.project_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.unitedheavylift.project_manager.dto.ContactOverview;
import com.unitedheavylift.project_manager.model.Contact;

/**
 * Data access for customer contacts. Spring Data generates the implementation.
 */
public interface ContactRepository extends JpaRepository<Contact, Integer> {

    /**
     * Returns all contacts of a customer, sorted by name.
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.ContactOverview(
                       c.firstName, c.lastName, c.email, c.phone)
            from Contact c
            where c.customer.id = :customerId
            order by c.lastName, c.firstName
            """)
    List<ContactOverview> findOverviewsForCustomer(@Param("customerId") Integer customerId);

}