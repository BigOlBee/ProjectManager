package com.unitedheavylift.project_manager.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Link between a project and a customer contact who acts as
 * contact person for that project.
 */
@Entity 
@Table(name ="project_contact")
public class ProjectContact {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // LAZY: project and contact are only loaded when explicitly requested (JOIN FETCH)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_id")    
    private Contact contact;

    /** Required by JPA. Not intended for use in application code. */
    protected ProjectContact() {
    }

    public Integer getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public Contact getContactId() {
        return contact;
    }

    
}
