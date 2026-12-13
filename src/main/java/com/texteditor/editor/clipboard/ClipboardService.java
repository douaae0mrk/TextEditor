package com.texteditor.editor.clipboard;

import java.util.Optional;

public interface ClipboardService {

    boolean writeText(String text);

    Optional<String> readText();
}