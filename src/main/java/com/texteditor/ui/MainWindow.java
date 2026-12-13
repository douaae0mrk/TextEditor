package com.texteditor.ui;

import com.texteditor.editor.Editor;
import com.texteditor.editor.EditorController;
import com.texteditor.editor.PlainText;
import com.texteditor.io.FileManager;

import com.texteditor.rope.Rope;

import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class MainWindow {

    private final Stage stage;
    private final Editor editor;
    private final EditorController controller;
    private final EditorView editorView;
    private final FileManager fileManager;
    private Stage benchmarkStage;
    private double inspectorDividerPosition = 0.62;
    private RopeVisualizationWindow visualizationWindow;

    private Path currentFile;
    private boolean modified = false;

    public MainWindow(
            Stage stage,
            Editor editor,
            EditorController controller,
            EditorView editorView,
            FileManager fileManager,
            Rope rope) {

        this.stage = stage;
        this.editor = editor;
        this.controller = controller;
        this.editorView = editorView;
        this.fileManager = fileManager;

        EditorToolbar toolbar = new EditorToolbar(
                editorView,
                this::newDocument,
                this::openDocument,
                this::saveDocument,
                this::saveDocumentAs
        );

        BorderPane root = new BorderPane();

        FindReplaceBar searchBar = new FindReplaceBar(
                editor,
                controller,
                editorView
        );

        SplitPane editorSplit = new SplitPane(editorView);
        editorSplit.getStyleClass().add("editor-split-pane");
        editorView.setMinWidth(220);

        MenuBar menuBar = createViewMenu(editorSplit, rope);

        menuBar.getMenus().add(
                0, createSearchMenu(searchBar)
        );

        root.setTop(new VBox(menuBar, toolbar));

        root.setBottom(searchBar);
        root.setCenter(editorSplit);

        Scene scene = new Scene(root, 1000, 650);

        scene.getStylesheets().add(editorStylesheet());

        stage.setMinWidth(600);
        stage.setMinHeight(400);
        stage.setScene(scene);

        controller.addDocumentChangeListener(() -> {
            if (!modified) {
                modified = true;
                updateTitle();
            }
        });

        stage.setOnCloseRequest(event -> {
            if (!confirmUnsavedChanges()) {
                event.consume();
            }
        });

        configureShortcuts(scene);
        updateTitle();
    }

    // --------------------------------------------------
    // Document operations
    // --------------------------------------------------

    public void newDocument() {
        if (!confirmUnsavedChanges()) {
            return;
        }

        loadDocument("", null);
    }

    public void openDocument() {
        if (!confirmUnsavedChanges()) {
            return;
        }

        FileChooser chooser = createFileChooser(
                "Open document"
        );

        File file = chooser.showOpenDialog(stage);

        if (file == null) {
            return;
        }

        try {
            String text = fileManager.open(file.toPath());

            loadDocument(
                    PlainText.normalize(text),
                    file.toPath()
            );

        } catch (IOException e) {
            showError(
                    "Unable to open file",
                    e.getMessage()
            );
        }
    }

    public boolean saveDocument() {
        if (currentFile == null) {
            return saveDocumentAs();
        }

        return saveTo(currentFile);
    }

    public boolean saveDocumentAs() {
        FileChooser chooser = createFileChooser(
                "Save document"
        );

        chooser.setInitialFileName(
                currentFile == null
                        ? "Untitled.txt"
                        : currentFile.getFileName().toString()
        );

        File file = chooser.showSaveDialog(stage);

        if (file == null) {
            return false;
        }

        return saveTo(file.toPath());
    }

    // --------------------------------------------------
    // Internal document management
    // --------------------------------------------------

    private void loadDocument(String text, Path path) {

        if (!editor.getText().equals(text)) {

            boolean success = controller.handleLoadDocument(text);

            if (!success) {
                showError(
                        "Unable to load document",
                        "The document could not be replaced."
                );
                return;
            }
        }

        controller.clearHistory();

        editor.setCursorPosition(0);
        editorView.refreshFromEditor();

        currentFile = path;
        modified = false;

        updateTitle();
        editorView.focusEditor();
    }

    private boolean saveTo(Path path) {
        try {
            fileManager.save(path, editor.getText());

            currentFile = path;
            modified = false;

            updateTitle();

            return true;

        } catch (IOException e) {
            showError(
                    "Unable to save file",
                    e.getMessage()
            );

            return false;
        }
    }

    // --------------------------------------------------
    // Unsaved changes
    // --------------------------------------------------

    private boolean confirmUnsavedChanges() {

        if (!modified) {
            return true;
        }

        ButtonType save = new ButtonType(
                "Save",
                ButtonBar.ButtonData.YES
        );

        ButtonType discard = new ButtonType(
                "Discard",
                ButtonBar.ButtonData.NO
        );

        Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Do you want to save your changes?",
                save,
                discard,
                ButtonType.CANCEL
        );

        alert.initOwner(stage);
        alert.getDialogPane().getStylesheets().add(editorStylesheet());
        alert.setTitle("Unsaved changes");
        alert.setHeaderText(
                "The current document has unsaved changes."
        );

        ButtonType result = alert.showAndWait()
                .orElse(ButtonType.CANCEL);

        if (result == save) {
            return saveDocument();
        }

        return result == discard;
    }

    // --------------------------------------------------
    // UI helpers
    // --------------------------------------------------

    private FileChooser createFileChooser(String title) {

        FileChooser chooser = new FileChooser();

        chooser.setTitle(title);

        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter(
                        "Text files", "*.txt"
                ),
                new FileChooser.ExtensionFilter(
                        "All files", "*.*"
                )
        );

        return chooser;
    }

    private void updateTitle() {

        String fileName = currentFile == null
                ? "Untitled"
                : currentFile.getFileName().toString();

        stage.setTitle(
                (modified ? "* " : "")
                        + fileName
                        + " - Rope Text Editor"
        );
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.initOwner(stage);
        alert.getDialogPane().getStylesheets().add(editorStylesheet());
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private String editorStylesheet() {
        return getClass().getResource("/styles/editor.css").toExternalForm();
    }

    private void configureShortcuts(Scene scene) {

        scene.getAccelerators().put(
                new KeyCodeCombination(
                        KeyCode.N,
                        KeyCombination.SHORTCUT_DOWN
                ),
                this::newDocument
        );

        scene.getAccelerators().put(
                new KeyCodeCombination(
                        KeyCode.O,
                        KeyCombination.SHORTCUT_DOWN
                ),
                this::openDocument
        );

        scene.getAccelerators().put(
                new KeyCodeCombination(
                        KeyCode.S,
                        KeyCombination.SHORTCUT_DOWN
                ),
                this::saveDocument
        );

        scene.getAccelerators().put(
                new KeyCodeCombination(
                        KeyCode.S,
                        KeyCombination.SHORTCUT_DOWN,
                        KeyCombination.SHIFT_DOWN
                ),
                this::saveDocumentAs
        );
    }

    public void show() {
        stage.show();
        editorView.focusEditor();
    }


    private MenuBar createViewMenu(SplitPane editorSplit, Rope rope) {
        MenuItem visualization = new MenuItem("Rope Visualization");
        visualization.setOnAction(event -> showRopeVisualization());

        RopeDebugPanel panel = new RopeDebugPanel();
        RopeVisualizationWindow.styleDebugPanel(panel);
        panel.getStyleClass().add("live-inspector");
        panel.setMinWidth(300);
        panel.setPrefWidth(440);
        panel.setMaxWidth(Double.MAX_VALUE);
        panel.getTreeView().setMinWidth(0);
        panel.getTreeView().setMaxWidth(Double.MAX_VALUE);
        panel.setVisible(false);
        panel.setRope(rope);
        controller.addDocumentChangeListener(panel::requestRefresh);

        CheckMenuItem inspector = new CheckMenuItem("Live Rope Inspector");
        inspector.selectedProperty().addListener((observable, wasSelected, selected) -> {
            if (selected) {
                editorSplit.getItems().add(panel);
                editorSplit.setDividerPositions(inspectorDividerPosition);
                panel.setVisible(stage.isShowing());
            } else {
                inspectorDividerPosition = editorSplit.getDividerPositions()[0];
                panel.setVisible(false);
                editorSplit.getItems().remove(panel);
            }
        });
        // A hidden Stage does not automatically change a child's visible property.
        stage.showingProperty().addListener((observable, wasShowing, showing) ->
                panel.setVisible(showing && inspector.isSelected()));

        MenuItem benchmarks = new MenuItem("Performance Benchmarks");
        benchmarks.setOnAction(event -> showBenchmarks());

        Menu view = new Menu("View");
        view.getItems().addAll(visualization, inspector, benchmarks);
        return new MenuBar(view);
    }

    private void showRopeVisualization() {
        if (visualizationWindow == null) {
            visualizationWindow = new RopeVisualizationWindow(stage, editor::getText);
        }
        visualizationWindow.show();
    }

    private void showBenchmarks() {

        if (benchmarkStage == null) {

            ScrollPane scrollPane = new ScrollPane(new BenchmarkView());
            scrollPane.getStyleClass().add("benchmark-scroll");

            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(false);

            benchmarkStage = new Stage();

            benchmarkStage.initOwner(stage);
            benchmarkStage.setTitle("Performance Benchmarks");

            Scene benchmarkScene = new Scene(scrollPane, 1100, 850);
            benchmarkScene.getStylesheets().add(editorStylesheet());
            benchmarkStage.setScene(benchmarkScene);

            benchmarkStage.setMinWidth(800);
            benchmarkStage.setMinHeight(600);
        }

        benchmarkStage.show();
        benchmarkStage.toFront();
    }

    private Menu createSearchMenu(FindReplaceBar searchBar) {

        MenuItem find = new MenuItem("Find");

        find.setAccelerator(
                new KeyCodeCombination(
                        KeyCode.F,
                        KeyCombination.SHORTCUT_DOWN
                )
        );

        find.setOnAction(
                event -> searchBar.open(false)
        );

        MenuItem replace = new MenuItem("Replace");

        replace.setAccelerator(
                new KeyCodeCombination(
                        KeyCode.H,
                        KeyCombination.SHORTCUT_DOWN
                )
        );

        replace.setOnAction(
                event -> searchBar.open(true)
        );

        Menu search = new Menu("Search");

        search.getItems().addAll(find, replace);

        return search;
    }

}
