
package com.texteditor;

import com.texteditor.editor.Editor;
import com.texteditor.editor.EditorController;
import com.texteditor.editor.clipboard.JavaFxClipboardService;
import com.texteditor.io.FileManager;
import com.texteditor.rope.Rope;
import com.texteditor.ui.EditorView;
import com.texteditor.ui.MainWindow;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Rope rope = new Rope();

        Editor editor = new Editor(rope);

        EditorController controller =
                new EditorController(
                        editor,
                        new JavaFxClipboardService()
                );

        FileManager fileManager = new FileManager();

        EditorView editorView =
                new EditorView(editor, controller);

        MainWindow window = new MainWindow(
                stage,
                editor,
                controller,
                editorView,
                fileManager,
                rope
        );

        window.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
