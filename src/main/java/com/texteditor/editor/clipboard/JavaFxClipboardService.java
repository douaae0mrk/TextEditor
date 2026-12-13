package com.texteditor.editor.clipboard;

import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import com.texteditor.editor.PlainText;

import java.util.Optional;

public class JavaFxClipboardService implements ClipboardService {

    @Override
    public boolean writeText(String text) {
        ClipboardContent content = new ClipboardContent();
        content.putString(text);

        return Clipboard.getSystemClipboard()
                .setContent(content);
    }

    @Override
    public Optional<String> readText() {
        return Optional.ofNullable(
                        Clipboard.getSystemClipboard().getString()
                ).map(PlainText::normalize)
                .filter(text -> !text.isEmpty());
    }
}