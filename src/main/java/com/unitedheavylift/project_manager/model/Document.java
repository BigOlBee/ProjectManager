package com.unitedheavylift.project_manager.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Document uploaded to a project. The file is stored in a category
 * subfolder of the project folder; file type and relative path are
 * determined by the application.
 */
@Entity
@Table(name = "document")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String fileName;

    private String relativePath;

    // Lower-case file extension; null if the file has no extension
    private String fileType;

    private LocalDateTime uploadDate;

    // "email", "drawing", "contract", "datasheet" or "other" (String for now, enum later)
    private String category;

    // LAZY: the project is only loaded when explicitly requested (JOIN FETCH)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    // User who uploaded the document
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private AppUser uploadedBy;

    /** Required by JPA. Not intended for use in application code. */
    protected Document() {
    }

    public Integer getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public String getRelativePath() {
        return relativePath;
    }

    public String getFileType() {
        return fileType;
    }

    public LocalDateTime getUploadDate() {
        return uploadDate;
    }

    public String getCategory() {
        return category;
    }

    public Project getProject() {
        return project;
    }

    public AppUser getUploadedBy() {
        return uploadedBy;
    }

    
}
