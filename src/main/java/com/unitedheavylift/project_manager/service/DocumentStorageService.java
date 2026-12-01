package com.unitedheavylift.project_manager.service;

import com.unitedheavylift.project_manager.repository.AppUserRepository;
import com.unitedheavylift.project_manager.security.AppUserDetailsService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Stores project documents in the file system below documents.root:
 * one folder per project, one subfolder per document category.
 * The database only holds the paths; this class handles the files.
 */
@Service
public class DocumentStorageService {
    private final AppUserRepository appUserRepository;

    private final AppUserDetailsService appUserDetailsService;

    /** Subfolder for each value of document.category. */
    private static final Map<String, String> FOLDER_BY_CATEGORY = Map.of(
        "email", "Emails",
        "drawing", "Drawings",
        "contract", "Contracts",
        "datasheet", "Datasheets", 
        "other", "Other");

    private final Path documentsRoot;

    public DocumentStorageService(@Value("${documents.root}") String documentsRoot, AppUserDetailsService appUserDetailsService, AppUserRepository appUserRepository) {
        this.documentsRoot = Path.of(documentsRoot).toAbsolutePath().normalize();
        this.appUserDetailsService = appUserDetailsService;
        this.appUserRepository = appUserRepository;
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
    
    /**
     * Returns the subfolder for a category (value for document.relative_path).
     * 
     * @param category value of document.category, e.g. "drawing"
     * @return the folder name, e.g. "Drawings"
     * @throws IllegalArgumentException if the category is unknown
     */
    public String folderFor(String category) {
        String folderName = FOLDER_BY_CATEGORY.get(category);
        if (folderName == null) {
            throw new IllegalArgumentException("Unknown document category: " + category);
        }
        return folderName;
    }

    /**
     * First layer of protection against manipulated file names: 
     * keeps only the last part of the name ("../../a.txt" becomes "a.txt").
     * Public because the cleaned name is needed BEFORE storing
     * (duplicate check and database row come first).
     * 
     * @param rawName the name sent by the browser
     * @return the cleaned file name
     * @throws IllegalArgumentException if the name is empty or not a valid file name
     */
    public String cleanFileName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            throw new IllegalArgumentException("No file name");
        }
        try {
            Path nameOnly = Path.of(rawName).getFileName();
            if (nameOnly == null) {
                throw new IllegalArgumentException("Invalid file name: " + rawName);
            }
            return nameOnly.toString();
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("Invalid file name: " + rawName, e);
        }
    }

    /**
     * Stores an uploaded file in the category subfolder of a project. 
     * An existing file with the same name is never overwritten.
     * 
     * @param basePath  project path relative to documents.root
     * @param category  value of document.category
     * @param fileName  cleaned file name (see {@link #cleanFileName(String)})
     * @param file      the uploaded file (must not be empty)
     * @throws IllegalArgumentException if the target lies outside the category folder
     *                                  or the category is unknown
     * @throws java.nio.file.FileAlreadyExistsException if a file with this name already exists
     * @throws IOException if the file cannot be written
     */
    public void store(String basePath, String category, String fileName, MultipartFile file)
            throws IOException {
        Path categoryFolder = documentsRoot.resolve(basePath).resolve(folderFor(category)).normalize();
        Path targetFile = categoryFolder.resolve(fileName).normalize();
        /**
         * Second layer of protection: the target must lie INSIDE the category folder.
         * Catches names like ".." and "." that would pass cleanFileName().
         */
        if (!targetFile.startsWith(categoryFolder) || targetFile.equals(categoryFolder)) {
            throw new IllegalArgumentException("Invalid file name: " + fileName);
        }
        // Safety net in case the folder was deleted manually
        Files.createDirectories(categoryFolder);
        
        // Files.copy refuses to overwrite (unlike MultipartFile.transferTo)
        try (InputStream content = file.getInputStream()) {
            Files.copy(content, targetFile);
        }
    }
}
