package com.unitedheavylift.project_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.unitedheavylift.project_manager.dto.DocumentOverview;
import com.unitedheavylift.project_manager.model.Document;

/**
 * Data access for documents. Spring Data generates the implementation.
 */
public interface DocumentRepository extends JpaRepository<Document, Integer> {

    /**
     * Returns all documents of a project for the project page, newest first.
     *
     * @param projectId id of the project
     * @return document rows, never null
     */
    @Query("""
            select new com.unitedheavylift.project_manager.dto.DocumentOverview(
                       d.fileName, d.category, d.fileType,
                       u.firstName, u.lastName, d.uploadDate)
            from Document d
            join d.uploadedBy u
            where d.project.id = :projectId
            order by d.uploadDate desc, d.fileName
            """)
    List<DocumentOverview> findProjectOverviews(@Param("projectId") Integer projectId);
    
    /**
     * Checks whether a project already has a document with this name,
     * ignoring upper/lower case (Windows does not distinguish
     * "Quote.pdf" and "quote.pdf").
     * 
     * @param projectId id of the project
     * @param fileName cleaned file name
     * @return true if the name is already used in this project
     */
    boolean existsByProjectIdAndFileNameIgnoreCase(Integer projectId, String fileName);
}