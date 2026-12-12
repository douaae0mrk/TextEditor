
package com.texteditor.ui;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainWindow {

    private final Stage stage;
    private final EditorView editorView;

    public MainWindow(Stage stage,
                      EditorView editorView) {

        this.stage = stage;
        this.editorView = editorView;

        EditorToolbar toolbar =
                new EditorToolbar(editorView);

        BorderPane root = new BorderPane();

        root.setTop(toolbar);
        root.setCenter(editorView);

        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("Rope Text Editor");
        stage.setMinWidth(600);
        stage.setMinHeight(400);
        stage.setScene(scene);
    }

    public void show() {
        stage.show();
        editorView.focusEditor();
    }
}
