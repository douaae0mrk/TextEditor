package com.texteditor.ui;

import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import com.texteditor.editor.Editor;
import com.texteditor.editor.EditorController;

public class EditorView extends BorderPane {

    private final Editor editor;
    private final EditorController controller;
    private TextArea textArea;

    public EditorView(Editor editor, EditorController controller) {
        this.editor = editor;
        this.controller = controller;
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void refresh() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void updateCursor() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void updateSelection() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void updateLineNumbers() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void setEditable(boolean editable) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}