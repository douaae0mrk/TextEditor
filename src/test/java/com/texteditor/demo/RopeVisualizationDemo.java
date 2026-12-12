package com.texteditor.demo;

import com.texteditor.rope.Rope;
import com.texteditor.ui.RopeDebugPanel;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RopeVisualizationDemo extends Application {

    private static final int LARGE_DOCUMENT_SIZE =
            5 * 1024 * 1024;

    private Rope rope = new Rope("Hello World");

    private RopeDebugPanel debugPanel;

    private final TextField positionField =
            new TextField("5");

    private final TextField textField =
            new TextField(" beautiful");

    private final TextField endField =
            new TextField("11");

    private final Label previewLabel = new Label();
    private final Label statusLabel = new Label("Ready");

    @Override
    public void start(Stage stage) {

        debugPanel = new RopeDebugPanel();
        debugPanel.setRope(rope);

        debugPanel.setPrefWidth(450);

        debugPanel.managedProperty().bind(
                debugPanel.visibleProperty()
        );

        BorderPane root = new BorderPane();

        root.setPadding(new Insets(15));
        root.setCenter(createControls());
        root.setRight(debugPanel);

        BorderPane.setMargin(
                debugPanel,
                new Insets(0, 0, 0, 15)
        );

        updatePreview();

        Scene scene = new Scene(root, 1100, 650);

        stage.setTitle("Rope Visualization Demo");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createControls() {

        Button insertButton = new Button("Insert");
        Button deleteButton = new Button("Delete");

        Button loadButton = new Button("Load 5 MB");
        Button clearButton = new Button("Clear");

        Button toggleButton = new Button("Hide debug");
        Button refreshButton = new Button("Measure refresh");

        insertButton.setOnAction(event -> insertText());
        deleteButton.setOnAction(event -> deleteText());

        loadButton.setOnAction(event -> loadLargeDocument());
        clearButton.setOnAction(event -> clearDocument());

        refreshButton.setOnAction(event -> measureRefresh());

        toggleButton.setOnAction(event -> {

            boolean visible = !debugPanel.isVisible();

            debugPanel.setVisible(visible);

            toggleButton.setText(
                    visible ? "Hide debug" : "Show debug"
            );
        });

        previewLabel.setWrapText(true);
        statusLabel.setWrapText(true);

        return new VBox(
                12,

                new Label("Document preview:"),
                previewLabel,

                new Label("Position:"),
                positionField,

                new Label("Text to insert:"),
                textField,
                insertButton,

                new Label("Deletion end (exclusive):"),
                endField,
                deleteButton,

                new HBox(10, loadButton, clearButton),

                new HBox(10, toggleButton, refreshButton),

                statusLabel
        );
    }

    private void insertText() {

        try {

            int position = Integer.parseInt(
                    positionField.getText()
            );

            String text = textField.getText();

            if (text.isEmpty()) {
                return;
            }

            long start = System.nanoTime();

            rope.insert(position, text);

            long elapsed = System.nanoTime() - start;

            afterModification("Insertion", elapsed);

        } catch (NumberFormatException e) {

            statusLabel.setText("Enter a valid integer.");

        } catch (IndexOutOfBoundsException e) {

            statusLabel.setText("Invalid insertion position.");
        }
    }

    private void deleteText() {

        try {

            int start = Integer.parseInt(
                    positionField.getText()
            );

            int end = Integer.parseInt(
                    endField.getText()
            );

            if (start == end
                    && start >= 0
                    && end <= rope.length()) {

                return;
            }

            long before = System.nanoTime();

            rope.delete(start, end);

            long elapsed = System.nanoTime() - before;

            afterModification("Deletion", elapsed);

        } catch (NumberFormatException e) {

            statusLabel.setText("Enter valid integers.");

        } catch (IndexOutOfBoundsException e) {

            statusLabel.setText("Invalid deletion range.");
        }
    }

    private void loadLargeDocument() {

        String text = "A".repeat(LARGE_DOCUMENT_SIZE);

        long start = System.nanoTime();

        rope = new Rope(text);

        long elapsed = System.nanoTime() - start;

        debugPanel.setRope(rope);

        positionField.setText(
                String.valueOf(rope.length() / 2)
        );

        updatePreview();

        showTiming("Construction", elapsed);
    }

    private void clearDocument() {

        rope = new Rope();

        debugPanel.setRope(rope);

        positionField.setText("0");
        endField.setText("0");

        updatePreview();

        statusLabel.setText("Document cleared.");
    }

    private void afterModification(
            String operation, long elapsed) {

        updatePreview();

        debugPanel.requestRefresh();

        showTiming(operation, elapsed);
    }

    private void updatePreview() {

        int previewLength = Math.min(
                rope.length(), 100
        );

        String preview = previewLength == 0
                ? ""
                : rope.substring(0, previewLength);

        if (rope.length() > previewLength) {
            preview += "...";
        }

        previewLabel.setText(
                preview + "\n\nLength: " + rope.length()
        );
    }

    private void measureRefresh() {

        if (!debugPanel.isVisible()) {

            statusLabel.setText("Debug panel is hidden.");
            return;
        }

        long start = System.nanoTime();

        debugPanel.refreshNow();

        long elapsed = System.nanoTime() - start;

        showTiming("Debug refresh", elapsed);
    }

    private void showTiming(
            String operation, long nanoseconds) {

        statusLabel.setText(
                String.format(
                        "%s completed in %.3f ms",
                        operation,
                        nanoseconds / 1_000_000.0
                )
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}