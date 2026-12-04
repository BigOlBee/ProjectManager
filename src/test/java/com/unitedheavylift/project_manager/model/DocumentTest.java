package com.unitedheavylift.project_manager.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;


/**
 * Unit tests for the file type rule {@link Document#fileTypeOf(String)}.
 * No Spring context and no database: the rule is a plain static method.
 */
class DocumentTest {
    @Test
    void fileTypeOf_returnsLowercaseExtension() {
        String detectedType = Document.fileTypeOf("Report.PDF");
        assertEquals("pdf", detectedType);
    }

    @Test
    void fileTypeOf_usesTextAfterLastDot() {
        assertEquals("gz", Document.fileTypeOf("backup.tar.gz"));
    }

    @Test
    void fileTypeOf_ignoresSpacesInName() {
        assertEquals("txt", Document.fileTypeOf("bevy of.txt"));
    }

    @Test
    void fileTypeOf_returnsNullWithoutExtension() {
        assertNull(Document.fileTypeOf("Notes"));
    }

    @Test
    void fileTypeOf_returnsNullForTrailingDot() {
        assertNull(Document.fileTypeOf("file."));
    }

    @Test
    void fileTypeOf_returnsNullForInvalidCharacters() {
        assertNull(Document.fileTypeOf("f.tar-gz"));
    }

    @Test
    void fileTypeOf_returnsNullForTooLongExtension() {
        assertNull(Document.fileTypeOf("data.abcdefghijklmnopqrstu"));
    }
}