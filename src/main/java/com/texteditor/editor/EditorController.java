package com.texteditor.editor;

import com.texteditor.editor.clipboard.ClipboardService;
import com.texteditor.editor.clipboard.JavaFxClipboardService;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.function.BooleanSupplier;

import java.util.ArrayList;
import java.util.List;

/**
 * EditorController handles user interactions and coordinates actions
 * between the user interface and the Editor.
 *
 * It processes user input and translates keyboard actions and editing
 * commands into operations performed by the Editor.
 *
 * The EditorController does not directly manipulate the document's
 * underlying text storage or the internal Cursor and Selection objects.
 */
public class EditorController {

    private static final Logger LOGGER =
            Logger.getLogger(EditorController.class.getName());

    private final Editor editor;
    private final ClipboardService clipboard;

    private final List<DocumentChangeListener> listeners =
            new ArrayList<>();

    // Creates a controller for the specified editor.
    public EditorController(Editor editor) {
        this(editor, new JavaFxClipboardService());
    }

    public EditorController(Editor editor, ClipboardService clipboard) {
        this.editor = Objects.requireNonNull(editor);
        this.clipboard = Objects.requireNonNull(clipboard);
    }

    // Handles text input.
    public void handleTextInput(String text) {
        executeEdit("Insert text", () -> editor.insertText(text));
    }

    // Handles the Backspace key.
    public void handleBackspace() {
        if (editor.hasSelection()) {
            executeEdit("Backspace selection", () ->
                    editor.deleteText(
                            editor.getSelectionStart(),
                            editor.getSelectionEnd()
                    )
            );
        } else {
            int position = editor.getCursorPosition();

            if (position > 0) {
                executeEdit("Backspace", () ->
                        editor.deleteText(position - 1, position)
                );
            }
        }
    }

    // Handles the Delete key.
    public void handleDelete() {
        if (editor.hasSelection()) {
            executeEdit("Delete selection", () ->
                    editor.deleteText(
                            editor.getSelectionStart(),
                            editor.getSelectionEnd()
                    )
            );
        } else {
            int position = editor.getCursorPosition();

            if (position < editor.getLength()) {
                executeEdit("Delete", () ->
                        editor.deleteText(position, position + 1)
                );
            }
        }
    }

    // Handles left arrow navigation.
    public void handleArrowLeft() {
        editor.moveCursorLeft();
    }

    // Handles right arrow navigation.
    public void handleArrowRight() {
        editor.moveCursorRight();
    }

    // Handles the Home key.
    public void handleHome() {
        editor.moveCursorToStart();
    }

    // Handles the End key.
    public void handleEnd() {
        editor.moveCursorToEnd();
    }

    // Updates the current selection.
    public void handleSelection(int start, int end) {
        if (start < 0 || end < start || end > editor.getLength()) {
            LOGGER.warning(
                    "Invalid selection range: [" + start + ", " + end + ")"
            );

            return;
        }

        editor.selectText(start, end);
    }

    // Selects the entire document.
    public void handleSelectAll() {
        editor.selectText(0, editor.getLength());
    }

    // Clears the current selection.
    public void handleClearSelection() {
        editor.clearSelection();
    }

    // Copies selected text to the system clipboard.
    public void handleCopy() {
        if (!editor.hasSelection()) {
            return;
        }

        clipboard.writeText(editor.getSelectedText());
    }

    // Cuts selected text and copies it to the clipboard.
    public void handleCut() {
        if (!editor.hasSelection()) {
            return;
        }

        int start = editor.getSelectionStart();
        int end = editor.getSelectionEnd();

        if (!clipboard.writeText(editor.getSelectedText())) {
            LOGGER.warning("Cut cancelled: clipboard write failed");
            return;
        }

        executeEdit("Cut", () -> editor.deleteText(start, end));
    }

    // Inserts clipboard content.
    public void handlePaste() {
        clipboard.readText().ifPresent(text ->
                executeEdit("Paste", () -> editor.insertText(text))
        );
    }

    private boolean executeEdit(
            String action,
            BooleanSupplier operation) {

        boolean modified;

        try {
            modified = operation.getAsBoolean();
        } catch (IndexOutOfBoundsException e) {
            LOGGER.log(
                    Level.SEVERE,
                    "Editing operation failed: " + action,
                    e
            );

            return false;
        }

        if (modified) {
            notifyDocumentChanged();
        }

        return modified;
    }

    public void addDocumentChangeListener(
            DocumentChangeListener listener) {

        Objects.requireNonNull(listener);

        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeDocumentChangeListener(
            DocumentChangeListener listener) {

        listeners.remove(listener);
    }

    private void notifyDocumentChanged() {
        for (DocumentChangeListener listener : List.copyOf(listeners)) {
            try {
                listener.onDocumentChanged();
            } catch (RuntimeException e) {
                LOGGER.log(
                        Level.SEVERE,
                        "Document change listener failed",
                        e
                );
            }
        }
    }

    public boolean handleReplace(int start, int end, String text) {
        return executeEdit(
                "Replace text",
                () -> editor.replaceText(start, end, text)
        );
    }
}