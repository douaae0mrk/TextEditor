
package com.texteditor.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Separator;
import javafx.scene.control.ToolBar;

public class EditorToolbar extends ToolBar {

    public EditorToolbar(
            EditorView view,
            Runnable onNew,
            Runnable onOpen,
            Runnable onSave,
            Runnable onSaveAs) {

        getItems().addAll(
                createButton("New", onNew),
                createButton("Open", onOpen),
                createButton("Save", onSave),
                createButton("Save As", onSaveAs),

                new Separator(),

                createButton("Undo", view::undo),
                createButton("Redo", view::redo),

                new Separator(),

                createButton("Cut", view::cut),
                createButton("Copy", view::copy),
                createButton("Paste", view::paste),

                new Separator(),

                createButton("Select All", view::selectAll)
        );
    }

    private Button createButton(String title,
                                Runnable action) {

        Button button = new Button(title);

        button.setFocusTraversable(false);
        button.setOnAction(event -> action.run());

        return button;
    }
}
