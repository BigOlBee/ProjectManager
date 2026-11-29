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
 * Membership of a user in a project, including the user's role
 * in that project (lead, contributor or guest).
 */
@Entity
@Table(name = "project_member")
public class ProjectMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // LAZY: project and user are only loaded when explicitly requested (JOIN FETCH)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")    
    private AppUser user;

    // "lead", "contributor" or "guest" (String for now, enum later)
    private String memberRole;

    /** Required by JPA. Not intended for use in application code. */
    protected ProjectMember() {
    }

    /**
     * Creates a membership of a user in a project.
     *
     * @param project    the project
     * @param user       the member
     * @param memberRole "lead", "contributor" or "guest"
     */
    public ProjectMember(Project project, AppUser user, String memberRole) {
        this.project = project;
        this.user = user;
        this.memberRole = memberRole;
    }

    public Integer getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public AppUser getUser() {
        return user;
    }

    public String getMemberRole() {
        return memberRole;
    }

    

}
