
package com.texteditor.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileManagerTest {

    @TempDir
    Path tempDir;

    private final FileManager fileManager = new FileManager();

    @Test
    void testOpenFile() throws IOException {
        Path file = tempDir.resolve("document.txt");

        Files.writeString(file, "Hello World");

        assertEquals("Hello World", fileManager.open(file));
    }

    @Test
    void testSaveFile() throws IOException {
        Path file = tempDir.resolve("document.txt");

        fileManager.save(file, "Hello World");

        assertEquals("Hello World", Files.readString(file));
    }

    @Test
    void testOverwriteExistingFile() throws IOException {
        Path file = tempDir.resolve("document.txt");

        fileManager.save(file, "Original content");
        fileManager.save(file, "New content");

        assertEquals("New content", fileManager.open(file));
    }

    @Test
    void testSaveEmptyDocument() throws IOException {
        Path file = tempDir.resolve("document.txt");

        fileManager.save(file, "");

        assertEquals("", fileManager.open(file));
    }

    @Test
    void testUnicodeText() throws IOException {
        Path file = tempDir.resolve("document.txt");

        String text = "Bonjour, مرحبا, café";

        fileManager.save(file, text);

        assertEquals(text, fileManager.open(file));
    }

    @Test
    void testOpenNonExistingFile() {
        Path file = tempDir.resolve("missing.txt");

        assertThrows(
                IOException.class,
                () -> fileManager.open(file)
        );
    }
}
