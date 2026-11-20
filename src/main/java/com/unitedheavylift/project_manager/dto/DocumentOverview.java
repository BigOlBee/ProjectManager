package com.unitedheavylift.project_manager.dto;

import com.unitedheavylift.project_manager.util.NameFormatter;
import java.time.LocalDateTime;

public record DocumentOverview(String fileName,
                               String category,
                               String fileType,
                               String uploaderFirstName,
                               String uploaderLastName,
                               LocalDateTime uploadDate) {

    /**
     * Returns the display name of the user who uploaded the document.
     */
    public String uploaderName() {
        return NameFormatter.fullName(uploaderFirstName, uploaderLastName);
    }
}
