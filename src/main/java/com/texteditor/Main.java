
package com.texteditor;

import com.texteditor.editor.Editor;
import com.texteditor.editor.EditorController;
import com.texteditor.editor.clipboard.JavaFxClipboardService;
import com.texteditor.io.FileManager;
import com.texteditor.rope.Rope;
import com.texteditor.spellchecker.SpellChecker;
import com.texteditor.ui.EditorView;
import com.texteditor.ui.MainWindow;

import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        Rope rope = new Rope();

        Editor editor = new Editor(rope);

        EditorController controller =
                new EditorController(
                        editor,
                        new JavaFxClipboardService()
                );

        FileManager fileManager = new FileManager();

        SpellChecker spellChecker = new SpellChecker();

        EditorView editorView =
                new EditorView(
                        editor,
                        controller,
                        spellChecker
                );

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
