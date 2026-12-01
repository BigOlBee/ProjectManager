package com.unitedheavylift.project_manager.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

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

    /**
     * Allowed values of document.category, in display order ("other" last,
     * that is the default). Counterpart in the database: CHECK on 
     * document.category; folder mapping in DocumentStorageService.
     */
    public static final List<String> CATEGORIES = 
            List.of("email", "drawing", "contract", "datasheet", "other");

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

    /**
     * Creates a nwe document row. Upload time and file type are set here,
     * not by the browser and not by the database defaults.
     * 
     * @param project       the project the document belongs to
     * @param fileName      cleaned file name
     * @param category      one of {@link #CATEGORIES}
     * @param relativePath  category subfolder, e.g. "Drawings"
     * @param uploadedBy    the logged-in user
     */
    public Document(Project project, String fileName, String category,
                    String relativePath, AppUser uploadedBy) {
        this.project = project;
        this.fileName = fileName;
        this.category = category;
        this.relativePath = relativePath;
        this.uploadedBy = uploadedBy;
        this.fileType = fileTypeOf(fileName);
        this.uploadDate = LocalDateTime.now();
    }

    /**
     * Determines the file type from the extension (after the last dot, lower case).
     * Same rule as the CHECK constraint on document.file_type.
     * 
     * @param fileName the file name
     * @return the file type, e.g. "pdf", or null if there is no valid extension
     */
    public static String fileTypeOf(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot == -1 || lastDot == fileName.length() -1) {
            return null;
        }
        // Locale.ROOT: same result on every system (no language-specific case rules)
        String fileType = fileName.substring(lastDot + 1).toLowerCase(Locale.ROOT);
        return fileType.matches("[a-z0-9]{1,20}") ? fileType : null;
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
