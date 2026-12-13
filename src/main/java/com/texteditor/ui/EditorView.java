
package com.texteditor.ui;

import com.texteditor.editor.Editor;
import com.texteditor.editor.EditorController;
import com.texteditor.editor.PlainText;

import com.texteditor.spellchecker.SpellChecker;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextFormatter;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;

/**
 * Displays the document and forwards user edits
 * to the EditorController.
 */
public class EditorView extends BorderPane {

    private final Editor editor;
    private final EditorController controller;
    private final TextArea textArea;

    private boolean synchronizing = false;

    public EditorView(
            Editor editor,
            EditorController controller,
            SpellChecker spellChecker) {

        this.editor = editor;
        this.controller = controller;

        textArea = new TextArea() {

            @Override
            public void copy() {
                controller.handleCopy();
            }

            @Override
            public void cut() {
                controller.handleCut();
            }

            @Override
            public void paste() {
                controller.handlePaste();
            }
        };

        textArea.setWrapText(false);

        textArea.getStyleClass().add("editor-text-area");

        textArea.setPromptText("Start typing...");

        textArea.setTextFormatter(
                new TextFormatter<String>(this::handleChange)
        );

        controller.addDocumentChangeListener(
                this::refreshFromEditor
        );

        configureContextMenu(spellChecker);
        configureKeyboard();

        setCenter(textArea);

        refreshFromEditor();
    }

    /**
     * Processes text and selection changes before
     * JavaFX applies them to the TextArea.
     */
    private TextFormatter.Change handleChange(
            TextFormatter.Change change) {

        if (synchronizing) {
            return change;
        }

        // Navigation and selection changes.
        if (!change.isContentChange()) {
            int anchor = change.getAnchor();
            int caret = change.getCaretPosition();

            if (anchor == caret) {
                editor.setCursorPosition(caret);
            } else {
                controller.handleSelection(
                        Math.min(anchor, caret),
                        Math.max(anchor, caret)
                );
            }

            return change;
        }

        // Text modifications.
        String original = change.getText();
        String text = PlainText.normalize(original);

        if (!original.isEmpty() && text.isEmpty()) {
            return null;
        }

        synchronizing = true;

        try {
            boolean modified = controller.handleReplace(
                    change.getRangeStart(),
                    change.getRangeEnd(),
                    text
            );

            if (!modified) {
                return null;
            }

            change.setText(text);

            int cursor = editor.getCursorPosition();

            change.setAnchor(cursor);
            change.setCaretPosition(cursor);

            return change;

        } finally {
            synchronizing = false;
        }
    }

    /**
     * Synchronizes the view after edits initiated
     * outside the TextArea, such as cut or paste.
     */
    public void refreshFromEditor() {
        if (synchronizing) {
            return;
        }

        synchronizing = true;

        try {
            textArea.setText(editor.getText());

            if (editor.hasSelection()) {
                textArea.selectRange(
                        editor.getSelectionStart(),
                        editor.getSelectionEnd()
                );
            } else {
                textArea.positionCaret(
                        editor.getCursorPosition()
                );
            }

        } finally {
            synchronizing = false;
        }
    }

    private void configureKeyboard() {
        textArea.addEventFilter(
                KeyEvent.KEY_PRESSED,
                event -> {

                    if (!event.isShortcutDown()) {
                        return;
                    }

                    if (event.getCode() == KeyCode.Z) {

                        if (event.isShiftDown()) {
                            redo();
                        } else {
                            undo();
                        }

                        event.consume();

                    } else if (event.getCode() == KeyCode.Y) {

                        redo();

                        event.consume();
                    }
                }
        );
    }

    private void configureContextMenu(
            SpellChecker spellChecker) {

        ContextMenu menu = new ContextMenu(
                menuItem("Undo", this::undo),
                menuItem("Redo", this::redo),

                new SeparatorMenuItem(),

                menuItem("Cut", this::cut),
                menuItem("Copy", this::copy),
                menuItem("Paste", this::paste),

                new SeparatorMenuItem(),

                menuItem("Select All", this::selectAll),

                new SeparatorMenuItem(),

                new SpellCheckMenu(
                        editor,
                        controller,
                        spellChecker
                )
        );

        textArea.setContextMenu(menu);
    }

    private MenuItem menuItem(String title,
                              Runnable action) {

        MenuItem item = new MenuItem(title);
        item.setOnAction(event -> action.run());

        return item;
    }

    public void copy() {
        textArea.copy();
    }

    public void cut() {
        textArea.cut();
    }

    public void paste() {
        textArea.paste();
    }

    public void selectAll() {
        textArea.selectAll();
    }

    public void focusEditor() {
        textArea.requestFocus();
    }

    public void undo() {
        controller.handleUndo();
    }

    public void redo() {
        controller.handleRedo();
    }

    public void selectRange(int start, int end) {
        textArea.requestFocus();
        textArea.selectRange(start, end);
    }
}
