
package com.texteditor.ui;

import com.texteditor.editor.Editor;
import com.texteditor.editor.EditorController;
import com.texteditor.editor.PlainText;
import com.texteditor.search.FindReplace;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class FindReplaceBar extends VBox {

    private final Editor editor;
    private final EditorController controller;
    private final EditorView editorView;

    private final TextField query = new TextField();
    private final TextField replacement = new TextField();
    private final Label status = new Label();

    public FindReplaceBar(
            Editor editor,
            EditorController controller,
            EditorView editorView) {

        this.editor = editor;
        this.controller = controller;
        this.editorView = editorView;

        query.setPromptText("Find text");
        replacement.setPromptText("Replace with");

        Button next = new Button("Find Next");
        Button replace = new Button("Replace");
        Button all = new Button("Replace All");
        Button close = new Button("Close");

        next.setOnAction(e -> findNext());
        replace.setOnAction(e -> replaceOne());
        all.setOnAction(e -> replaceAll());
        close.setOnAction(e -> close());

        query.setOnAction(e -> findNext());

        HBox first = new HBox(8, query, next, close);

        HBox second = new HBox(
                8, replacement, replace, all
        );

        first.setAlignment(Pos.CENTER_LEFT);
        second.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(query, Priority.ALWAYS);
        HBox.setHgrow(replacement, Priority.ALWAYS);

        setSpacing(8);
        setPadding(new Insets(10));

        getChildren().addAll(first, second, status);

        setVisible(false);
        setManaged(false);
    }

    public void open(boolean replaceMode) {

        setManaged(true);
        setVisible(true);

        status.setText("");

        if (replaceMode && !query.getText().isEmpty()) {
            replacement.requestFocus();
            replacement.selectAll();
        } else {
            query.requestFocus();
            query.selectAll();
        }
    }

    private void close() {

        setVisible(false);
        setManaged(false);

        editorView.focusEditor();
    }

    private boolean hasQuery() {

        if (query.getText().isEmpty()) {
            status.setText("Enter text to find.");
            return false;
        }

        return true;
    }

    private void findNext() {
        if (!hasQuery()) {
            return;
        }

        String value = query.getText();
        String text = editor.getText();

        int count = FindReplace.countOccurrences(text, value);

        if (count == 0) {
            status.setText("No matches found.");
            return;
        }

        int start = FindReplace.findNext(
                text,
                value,
                editor.getCursorPosition()
        );

        if (start >= 0) {
            editorView.selectRange(
                    start,
                    start + value.length()
            );
        }

        status.setText(
                count == 1
                        ? "1 occurrence found."
                        : count + " occurrences found."
        );
    }

    private void replaceOne() {

        if (!hasQuery()) return;

        String value = query.getText();

        if (!editor.hasSelection()
                || !editor.getSelectedText().equals(value)) {

            findNext();
            return;
        }

        boolean changed = controller.handleReplace(
                editor.getSelectionStart(),
                editor.getSelectionEnd(),
                PlainText.normalize(replacement.getText())
        );

        status.setText(
                changed
                        ? "Replaced one occurrence."
                        : "No change made."
        );
    }

    private void replaceAll() {

        if (!hasQuery()) return;

        String value = query.getText();

        String newText = PlainText.normalize(
                replacement.getText()
        );

        if (value.equals(newText)) {
            status.setText(
                    "Search and replacement are identical."
            );
            return;
        }

        FindReplace.Result result = FindReplace.replaceAll(
                editor.getText(),
                value,
                newText
        );

        if (result.count() == 0) {
            status.setText("No matches found.");
            return;
        }

        boolean changed = controller.handleReplace(
                0,
                editor.getLength(),
                result.text()
        );

        status.setText(
                changed
                        ? "Replaced " + result.count() + " occurrences."
                        : "No change made."
        );
    }
}
