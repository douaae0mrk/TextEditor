
package com.texteditor.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Handles reading and writing UTF-8 text documents.
 */
public class FileManager {

    public String open(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    public void save(Path path, String text) throws IOException {
        Files.writeString(path, text, StandardCharsets.UTF_8);
    }
}
