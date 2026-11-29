package com.unitedheavylift.project_manager.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Stores project documents in the file system below documents.root:
 * one folder per project, one subfolder per document category.
 * The database only holds the paths; this class handles the files.
 */
@Service
public class DocumentStorageService {
    /** Subfolder for each value of document.category. */
    private static final Map<String, String> FOLDER_BY_CATEGORY = Map.of(
        "email", "Emails",
        "drawing", "Drawings",
        "contract", "Contracts",
        "datasheet", "Datasheets", 
        "other", "Other");

    private final Path documentsRoot;

    public DocumentStorageService(@Value("${documents.root}") String documentsRoot) {
        this.documentsRoot = Path.of(documentsRoot).toAbsolutePath().normalize();
    }

    /**
     * Creates the project folder with all category subfolders.
     * Existing folders are left untouched.
     *
     * @param basePath project path relative to documents.root, e.g. "projects/Blade Storage"
     * @throws IOException if a folder cannot be created
     */
    public void createProjectFolders(String basePath) throws IOException {
        Path projectFolder = documentsRoot.resolve(basePath);
        for (String folderName : FOLDER_BY_CATEGORY.values()) {
            Files.createDirectories(projectFolder.resolve(folderName));
        }
    }

    /**
     * Checks whether the project folder already exists.
     *
     * @param basePath project path relative to documents.root
     * @return true if a file or folder with this path exists
     */
    public boolean projectFolderExists(String basePath) {
        return Files.exists(documentsRoot.resolve(basePath));
    }
    
}
