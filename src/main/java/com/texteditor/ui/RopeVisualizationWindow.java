package com.texteditor.ui;

import com.texteditor.rope.Rope;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

/** Independent workspace for experimenting with the Rope structure. */
public final class RopeVisualizationWindow {
    private static final int LARGE_DOCUMENT_SIZE = 5 * 1024 * 1024;
    private static final int PREVIEW_LIMIT = 240;

    private final Stage stage = new Stage();
    private final Supplier<String> editorText;
    private Rope rope = new Rope("Hello World");
    private final RopeDebugPanel debugPanel = new RopeDebugPanel();
    private final SplitPane split = new SplitPane();
    private final TextField position = new TextField("5");
    private final TextField insertion = new TextField(" beautiful");
    private final TextField end = new TextField("11");
    private final Label preview = new Label();
    private final Label length = new Label();
    private final Label status = new Label("Ready to experiment.");
    private final Button toggle = new Button("Hide tree");
    private double dividerPosition = 0.46;
    private boolean treeShown = true;

    public RopeVisualizationWindow(Stage owner, Supplier<String> editorText) {
        this.editorText = Objects.requireNonNull(editorText);
        stage.initOwner(owner);
        stage.setTitle("Rope Visualization | Text Editor");
        stage.setMinWidth(820);
        stage.setMinHeight(520);

        styleDebugPanel(debugPanel);
        debugPanel.setMinWidth(280);
        debugPanel.setMaxWidth(Double.MAX_VALUE);
        debugPanel.getTreeView().setMinWidth(0);
        debugPanel.getTreeView().setMaxWidth(Double.MAX_VALUE);
        debugPanel.setVisible(false);
        debugPanel.setRope(rope);

        ScrollPane controls = new ScrollPane(createControls());
        controls.getStyleClass().add("lab-scroll");
        controls.setFitToWidth(true);
        controls.setMinWidth(300);
        split.setOrientation(Orientation.HORIZONTAL);
        split.getStyleClass().add("lab-split");
        split.getItems().addAll(controls, debugPanel);
        split.setDividerPositions(dividerPosition);

        Label title = styledLabel("Rope visualization", "lab-title");
        Label subtitle = styledLabel("Explore tree structure and measure operations", "lab-muted");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label sandbox = styledLabel("INDEPENDENT WORKSPACE", "lab-tag");
        HBox header = new HBox(16, new VBox(5, title, subtitle), spacer, sandbox);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("lab-header");

        BorderPane root = new BorderPane(split);
        root.getStyleClass().add("rope-lab");
        root.setTop(header);
        Scene scene = new Scene(root, 1220, 800);
        scene.getStylesheets().add(Objects.requireNonNull(getClass()
                .getResource("/styles/rope-visualization.css")).toExternalForm());
        stage.setScene(scene);
        // A hidden Stage does not automatically make its child Nodes invisible.
        stage.setOnHidden(event -> debugPanel.setVisible(false));
        stage.setOnShown(event -> debugPanel.setVisible(treeShown));
        updatePreview();
    }

    /** Shared presentation for the sandbox and live document inspector. */
    static void styleDebugPanel(RopeDebugPanel panel) {
        panel.getStyleClass().add("lab-debug");
        panel.getChildren().stream()
                .filter(node -> node instanceof GridPane)
                .forEach(node -> node.getStyleClass().add("lab-statistics"));
        panel.getTreeView().getStyleClass().add("lab-tree");
    }

    public void show() {
        stage.show();
        stage.toFront();
    }

    private VBox createControls() {
        preview.getStyleClass().add("lab-preview");
        preview.setWrapText(true);
        preview.setMinWidth(0);
        preview.setMaxWidth(Double.MAX_VALUE);
        length.getStyleClass().add("lab-length");
        status.getStyleClass().add("lab-status");
        status.setWrapText(true);
        status.setMinWidth(0);
        status.setMaxWidth(Double.MAX_VALUE);

        VBox document = card("01  Document", "A short preview of the experimental Rope.",
                preview, length,
                buttons(button("Load 5 MiB", this::loadLargeDocument, true),
                        button("Use editor text", this::loadEditorText, false),
                        button("Clear", this::clearDocument, false)));

        position.setPromptText("0-based character index");
        insertion.setPromptText("Text to insert");
        end.setPromptText("Exclusive end index");
        position.setAccessibleText("Position, zero-based");
        insertion.setAccessibleText("Text to insert");
        end.setAccessibleText("Deletion end, exclusive");
        Button insertButton = button("Insert text", this::insertText, true);
        Button deleteButton = button("Delete range", this::deleteText, false);
        deleteButton.getStyleClass().add("lab-danger");
        insertion.setOnAction(event -> insertText());
        end.setOnAction(event -> deleteText());

        VBox operations = card("02  Edit operations", "Indices refer only to the experimental document.",
                field("Position / start index", position),
                field("Text to insert", insertion), insertButton,
                new Separator(), field("Deletion end (exclusive)", end), deleteButton);

        toggle.setOnAction(event -> toggleTree());
        VBox diagnostics = card("03  Diagnostics", "Measure snapshot and tree-model refresh (excludes rendering).",
                buttons(toggle, button("Measure refresh", this::measureRefresh, false)), status);

        VBox left = new VBox(16, document, operations, diagnostics);
        left.getStyleClass().add("lab-controls");
        left.setPadding(new Insets(20));
        return left;
    }

    private static Label styledLabel(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private static VBox card(String title, String description, javafx.scene.Node... content) {
        Label subtitle = styledLabel(description, "lab-muted");
        subtitle.setWrapText(true);
        subtitle.setMinWidth(0);
        VBox box = new VBox(12, styledLabel(title, "lab-section-title"), subtitle);
        box.getChildren().addAll(content);
        box.getStyleClass().add("lab-card");
        return box;
    }

    private static VBox field(String name, TextField input) {
        Label label = styledLabel(name, "lab-field-label");
        label.setLabelFor(input);
        return new VBox(6, label, input);
    }

    private static Button button(String name, Runnable action, boolean primary) {
        Button button = new Button(name);
        if (primary) button.getStyleClass().add("lab-primary");
        button.setOnAction(event -> action.run());
        return button;
    }

    private static javafx.scene.layout.FlowPane buttons(Button... buttons) {
        return new javafx.scene.layout.FlowPane(8, 8, buttons);
    }

    private void toggleTree() {
        if (treeShown) {
            dividerPosition = split.getDividerPositions()[0];
            debugPanel.setVisible(false);
            split.getItems().remove(debugPanel);
            treeShown = false;
            toggle.setText("Show tree");
        } else {
            split.getItems().add(debugPanel);
            split.setDividerPositions(dividerPosition);
            treeShown = true;
            debugPanel.setVisible(true);
            toggle.setText("Hide tree");
        }
    }

    private int readPosition(TextField field) {
        return Integer.parseInt(field.getText().trim());
    }

    private void insertText() {
        try {
            int index = readPosition(position);
            if (index < 0 || index > rope.length()) {
                showStatus("Position must be between 0 and " + rope.length() + ".", true);
                return;
            }
            String text = insertion.getText();
            if (text.isEmpty()) {
                showStatus("Enter text to insert.", true);
                return;
            }
            long start = System.nanoTime();
            rope.insert(index, text);
            long elapsed = System.nanoTime() - start;
            afterEdit("Insertion", elapsed);
        } catch (NumberFormatException e) {
            showStatus("Enter a valid integer position.", true);
        } catch (IndexOutOfBoundsException | IllegalArgumentException e) {
            showStatus("Insertion failed: " + e.getMessage(), true);
        }
    }

    private void deleteText() {
        try {
            int from = readPosition(position);
            int to = readPosition(end);
            if (from < 0 || from > to || to > rope.length()) {
                showStatus("Use 0 ≤ start ≤ end ≤ " + rope.length() + ".", true);
                return;
            }
            if (from == to) {
                showStatus("Empty range — nothing deleted.", false);
                return;
            }
            long start = System.nanoTime();
            rope.delete(from, to);
            long elapsed = System.nanoTime() - start;
            afterEdit("Deletion", elapsed);
        } catch (NumberFormatException e) {
            showStatus("Enter valid integer indices.", true);
        } catch (IndexOutOfBoundsException | IllegalArgumentException e) {
            showStatus("Deletion failed: " + e.getMessage(), true);
        }
    }

    private void loadLargeDocument() {
        loadText("A".repeat(LARGE_DOCUMENT_SIZE), "5 MiB construction");
    }

    private void loadEditorText() {
        loadText(editorText.get(), "Editor snapshot construction");
    }

    private void loadText(String text, String operation) {
        long start = System.nanoTime();
        rope = new Rope(text);
        long elapsed = System.nanoTime() - start;
        debugPanel.setRope(rope);
        position.setText(Integer.toString(rope.length() / 2));
        end.setText(Integer.toString(rope.length()));
        updatePreview();
        showTiming(operation, elapsed);
    }

    private void clearDocument() {
        rope = new Rope();
        debugPanel.setRope(rope);
        position.setText("0");
        end.setText("0");
        updatePreview();
        showStatus("Experimental document cleared.", false);
    }

    private void afterEdit(String operation, long elapsed) {
        updatePreview();
        debugPanel.requestRefresh();
        showTiming(operation, elapsed);
    }

    private void updatePreview() {
        int count = Math.min(rope.length(), PREVIEW_LIMIT);
        preview.setText(count == 0 ? "Empty document" : rope.substring(0, count)
                + (rope.length() > count ? "…" : ""));
        length.setText(String.format(Locale.US, "%,d UTF-16 code units", rope.length()));
    }

    private void measureRefresh() {
        if (!treeShown) {
            showStatus("Show the tree before measuring refresh.", true);
            return;
        }
        long start = System.nanoTime();
        debugPanel.refreshNow();
        showTiming("Debug refresh", System.nanoTime() - start);
    }

    private void showTiming(String operation, long nanos) {
        showStatus(String.format(Locale.US, "%s completed in %.3f ms", operation,
                nanos / 1_000_000.0), false);
    }

    private void showStatus(String message, boolean error) {
        status.setText(message);
        status.getStyleClass().remove("lab-error");
        if (error) status.getStyleClass().add("lab-error");
    }
}
