package com.unitedheavylift.project_manager.service;

import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.unitedheavylift.project_manager.model.AppUser;
import com.unitedheavylift.project_manager.model.Document;
import com.unitedheavylift.project_manager.model.Project;
import com.unitedheavylift.project_manager.repository.DocumentRepository;

/**
 * Business logic for project documents: keeps the database row and the
 * file in the document storage consistent.
 */
@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentStorageService documentStorageService;

    public DocumentService(DocumentRepository documentRepository,
                           DocumentStorageService documentStorageService) {
        this.documentRepository = documentRepository;
        this.documentStorageService = documentStorageService;
    }

    /**
     * Saves the document row and stores the file. The row is flushed first 
     * so that database constraints are checked before the file is written;
     * if storing the file fails, the row is rolled back.
     * 
     * @param project   the project (checked for upload permission by the caller)
     * @param fileName  cleaned file name
     * @param category  one of {@link Document#CATEGORIES}
     * @param file      the uploaded file (not empty)
     * @param uploader  the logged-in user
     * @return the saved document
     * @throws IOException if the file cannot be written 
     *             (including {@link java.nio.file.FileAlreadyExistsException})
     */
    @Transactional 
    public Document uploadDocument(Project project, String fileName, String category,
                                   MultipartFile file, AppUser uploader) throws IOException {

        String relativePath = documentStorageService.folderFor(category);
        // Flush so that database constraints are checked before the file is written
        Document document = documentRepository.saveAndFlush(
            new Document(project, fileName, category, relativePath, uploader));
        documentStorageService.store(project.getBasePath(), category, fileName, file);

        return document;
        }
}
