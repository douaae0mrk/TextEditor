package com.texteditor.editor;

import com.texteditor.editor.clipboard.ClipboardService;
import com.texteditor.editor.clipboard.JavaFxClipboardService;
import java.util.Objects;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.function.BooleanSupplier;
import com.texteditor.history.Command;
import com.texteditor.history.InsertCommand;
import com.texteditor.history.DeleteCommand;
import com.texteditor.history.ReplaceCommand;
import com.texteditor.history.UndoRedoManager;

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

    private final UndoRedoManager history = new UndoRedoManager();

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
        int start = editor.hasSelection()
                ? editor.getSelectionStart()
                : editor.getCursorPosition();

        int end = editor.hasSelection()
                ? editor.getSelectionEnd()
                : editor.getCursorPosition();

        handleReplace(start, end, text);
    }

    public void handleBackspace() {
        if (editor.hasSelection()) {
            handleReplace(
                    editor.getSelectionStart(),
                    editor.getSelectionEnd(),
                    ""
            );
            return;
        }

        int cursor = editor.getCursorPosition();

        if (cursor > 0) {
            handleReplace(cursor - 1, cursor, "");
        }
    }

    public void handleDelete() {
        if (editor.hasSelection()) {
            handleReplace(
                    editor.getSelectionStart(),
                    editor.getSelectionEnd(),
                    ""
            );
            return;
        }

        int cursor = editor.getCursorPosition();

        if (cursor < editor.getLength()) {
            handleReplace(cursor, cursor + 1, "");
        }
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

        handleReplace(start, end, "");
    }

    public void handlePaste() {
        clipboard.readText().ifPresent(this::handleTextInput);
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
        return executeEdit("Replace text", () -> {

            if (text == null) {
                throw new IllegalArgumentException(
                        "Text cannot be null"
                );
            }

            if (start < 0 || end < start
                    || end > editor.getLength()) {
                throw new IndexOutOfBoundsException(
                        "Invalid replacement range"
                );
            }

            // Ignore operations that do not modify the document.
            if (start == end && text.isEmpty()) {
                return false;
            }

            if (end - start == text.length()
                    && editor.getTextRange(start, end).equals(text)) {
                return false;
            }

            Command command;

            if (start == end
                    && start == editor.getCursorPosition()
                    && !editor.hasSelection()) {

                command = new InsertCommand(editor, text);

            } else if (text.isEmpty()) {

                command = new DeleteCommand(editor, start, end);

            } else {

                command = new ReplaceCommand(
                        editor, start, end, text
                );
            }

            history.execute(command);

            return true;
        });
    }

    public void handleUndo() {
        executeEdit("Undo", () -> {
            if (!history.canUndo()) {
                return false;
            }

            history.undo();

            return true;
        });
    }

    public void handleRedo() {
        executeEdit("Redo", () -> {
            if (!history.canRedo()) {
                return false;
            }

            history.redo();

            return true;
        });
    }

    public boolean canUndo() {
        return history.canUndo();
    }

    public boolean canRedo() {
        return history.canRedo();
    }

    public void clearHistory() {
        history.clear();
    }

    public boolean handleLoadDocument(String text) {
        return executeEdit("Load document", () -> {
            boolean modified = editor.replaceText(
                    0, editor.getLength(), text
            );

            history.clear();

            return modified;
        });
    }
}