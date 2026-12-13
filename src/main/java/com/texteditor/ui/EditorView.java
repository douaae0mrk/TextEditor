package com.texteditor.ui;

import com.texteditor.editor.Editor;
import com.texteditor.editor.EditorController;
import com.texteditor.editor.PlainText;
import com.texteditor.spellchecker.SpellChecker;

import javafx.animation.PauseTransition;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.IndexRange;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.StyleClassedTextArea;
import org.fxmisc.richtext.model.StyledDocument;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Displays the document and routes editing operations through the controller. */
public class EditorView extends BorderPane {

    private static final Pattern WORD =
            Pattern.compile("\\p{L}+(?:['’]\\p{L}+)*");

    private static final Collection<String> NORMAL_STYLE =
            List.of("editor-document-text");
    private static final Collection<String> MISSPELLED_STYLE =
            List.of("editor-document-text", "misspelled");
    private static final int MAX_PARAGRAPH_LENGTH = 20_000;

    private final Editor editor;
    private final EditorController controller;
    private final SpellChecker spellChecker;
    private final StyleClassedTextArea textArea;

    private final PauseTransition spellCheckTimer =
            new PauseTransition(Duration.millis(400));

    private boolean synchronizing = false;
    private boolean highlighting = false;

    public EditorView(
            Editor editor,
            EditorController controller,
            SpellChecker spellChecker) {

        this.editor = editor;
        this.controller = controller;
        this.spellChecker = spellChecker;

        textArea = new StyleClassedTextArea(false) {
            @Override
            public void copy() {
                synchronizeSelection();
                controller.handleCopy();
            }

            @Override
            public void cut() {
                synchronizeSelection();
                controller.handleCut();
            }

            @Override
            public void paste() {
                synchronizeSelection();
                controller.handlePaste();
            }

            @Override
            public void replace(
                    int start,
                    int end,
                    StyledDocument<Collection<String>, String,
                            Collection<String>> replacement) {
                if (synchronizing) {
                    super.replace(start, end, replacement);
                    return;
                }
                handleUserEdit(start, end, replacement.getText());
            }

            @Override
            public void moveSelectedText(int position) {
                handleMoveSelectedText(position);
            }
        };

        textArea.setWrapText(false);
        textArea.getStyleClass().add("editor-text-area");
        // Attach the application rules after RichTextFX's own stylesheet.
        textArea.getStylesheets().add(getClass()
                .getResource("/styles/editor.css").toExternalForm());

        textArea.setUndoManager(null);
        textArea.setTextInsertionStyle(NORMAL_STYLE);

        textArea.selectionProperty().addListener(
                (observable, previous, current) -> synchronizeSelection());
        controller.addDocumentChangeListener(this::refreshFromEditor);

        configureContextMenu();
        configureKeyboard();
        configureSpellChecking();

        VirtualizedScrollPane<StyleClassedTextArea> scrollPane =
                new VirtualizedScrollPane<>(textArea);
        scrollPane.getStyleClass().add("editor-scroll-pane");

        // The prompt is independent of focus and does not receive mouse input.
        Label placeholder = new Label("Start typing...");
        placeholder.getStyleClass().add("editor-placeholder");
        placeholder.setMouseTransparent(true);
        placeholder.setFocusTraversable(false);
        placeholder.visibleProperty().bind(Bindings.createBooleanBinding(
                () -> textArea.getLength() == 0, textArea.lengthProperty()));
        placeholder.managedProperty().bind(placeholder.visibleProperty());

        StackPane editorStack = new StackPane(scrollPane, placeholder);
        editorStack.getStyleClass().add("editor-stack");
        StackPane.setAlignment(placeholder, Pos.TOP_LEFT);
        StackPane.setMargin(placeholder, new Insets(16, 0, 0, 20));
        setCenter(editorStack);

        refreshFromEditor();
    }

    private void handleUserEdit(int start, int end, String original) {
        synchronizeSelection();
        String text = PlainText.normalize(original);
        if (!original.isEmpty() && text.isEmpty()) {
            return;
        }
        synchronizing = true;
        try {
            if (!controller.handleReplace(start, end, text)) {
                return;
            }
            textArea.replaceText(start, end, text);
            textArea.moveTo(editor.getCursorPosition());
            textArea.requestFollowCaret();
        } finally {
            synchronizing = false;
        }
        scheduleSpellCheck();
    }

    private void synchronizeSelection() {
        if (synchronizing || highlighting) {
            return;
        }
        IndexRange selection = textArea.getSelection();
        int start = selection.getStart();
        int end = selection.getEnd();
        if (start < 0 || end > editor.getLength()) {
            return;
        }
        if (start == end) {
            editor.setCursorPosition(start);
        } else {
            controller.handleSelection(start, end);
        }
    }

    private void handleMoveSelectedText(int position) {
        IndexRange selection = textArea.getSelection();
        int start = selection.getStart();
        int end = selection.getEnd();
        if (position < 0 || position > editor.getLength()) {
            return;
        }
        if (start == end || (position >= start && position <= end)) {
            textArea.moveTo(position);
            textArea.requestFollowCaret();
            synchronizeSelection();
            return;
        }
        String selectedText = editor.getTextRange(start, end);
        if (position < start) {
            String intermediate = editor.getTextRange(position, start);
            handleUserEdit(position, end, selectedText + intermediate);
        } else {
            String intermediate = editor.getTextRange(end, position);
            handleUserEdit(start, position, intermediate + selectedText);
        }
    }

    public void refreshFromEditor() {
        if (synchronizing) {
            return;
        }
        synchronizing = true;
        try {
            String document = editor.getText();
            if (!textArea.getText().equals(document)) {
                textArea.replaceText(0, textArea.getLength(), document);
            }
            if (editor.hasSelection()) {
                textArea.selectRange(editor.getSelectionStart(),
                        editor.getSelectionEnd());
            } else {
                textArea.moveTo(editor.getCursorPosition());
            }
            textArea.requestFollowCaret();
        } finally {
            synchronizing = false;
        }
        scheduleSpellCheck();
    }

    // Debounced spelling checks for visible paragraphs.
    private void configureSpellChecking() {
        spellCheckTimer.setOnFinished(event -> highlightMisspelledWords());
        textArea.getVisibleParagraphs().addListener(
                (InvalidationListener) observable -> {
                    if (!highlighting) {
                        scheduleSpellCheck();
                    }
                });
    }

    private void scheduleSpellCheck() {
        spellCheckTimer.playFromStart();
    }

    private void highlightMisspelledWords() {
        if (synchronizing || highlighting) {
            return;
        }
        highlighting = true;
        try {
            List<Integer> visibleIndices = new ArrayList<>();
            int count = textArea.getVisibleParagraphs().size();
            for (int i = 0; i < count; i++) {
                int paragraphIndex = textArea.visibleParToAllParIndex(i);
                if (paragraphIndex >= 0
                        && paragraphIndex < textArea.getParagraphs().size()) {
                    visibleIndices.add(paragraphIndex);
                }
            }
            for (int paragraphIndex : visibleIndices) {
                highlightParagraph(paragraphIndex);
            }
        } finally {
            highlighting = false;
        }
    }

    private void highlightParagraph(int paragraphIndex) {
        var paragraph = textArea.getParagraph(paragraphIndex);
        if (paragraph.length() == 0 || paragraph.length() > MAX_PARAGRAPH_LENGTH) {
            return;
        }
        String text = paragraph.getText();
        Matcher matcher = WORD.matcher(text);
        StyleSpansBuilder<Collection<String>> builder = new StyleSpansBuilder<>();
        int lastEnd = 0;
        while (matcher.find()) {
            if (matcher.start() > lastEnd) {
                builder.add(NORMAL_STYLE, matcher.start() - lastEnd);
            }
            builder.add(spellChecker.checkWord(matcher.group())
                    ? NORMAL_STYLE : MISSPELLED_STYLE, matcher.end() - matcher.start());
            lastEnd = matcher.end();
        }
        if (lastEnd < text.length()) {
            builder.add(NORMAL_STYLE, text.length() - lastEnd);
        }
        StyleSpans<Collection<String>> styles = builder.create();
        if (!styles.equals(paragraph.getStyleSpans())) {
            textArea.setStyleSpans(paragraphIndex, 0, styles);
        }
    }

    private void configureKeyboard() {
        textArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (!event.isShortcutDown()) {
                return;
            }
            if (event.getCode() == KeyCode.Z) {
                if (event.isShiftDown()) {
                    redo();
                } else {
                    undo();
                }
            } else if (event.getCode() == KeyCode.Y) {
                redo();
            } else if (event.getCode() == KeyCode.C) {
                copy();
            } else if (event.getCode() == KeyCode.X) {
                cut();
            } else if (event.getCode() == KeyCode.V) {
                paste();
            } else if (event.getCode() == KeyCode.A) {
                selectAll();
            } else {
                return;
            }
            event.consume();
        });
    }

    private void configureContextMenu() {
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
                new SpellCheckMenu(editor, controller, spellChecker));
        menu.setOnHidden(event -> scheduleSpellCheck());
        textArea.setContextMenu(menu);
    }

    private MenuItem menuItem(String title, Runnable action) {
        MenuItem item = new MenuItem(title);
        item.setOnAction(event -> action.run());
        return item;
    }

    public void copy() { textArea.copy(); }
    public void cut() { textArea.cut(); }
    public void paste() { textArea.paste(); }

    public void selectAll() {
        textArea.selectAll();
        synchronizeSelection();
    }

    public void focusEditor() { textArea.requestFocus(); }
    public void undo() { controller.handleUndo(); }
    public void redo() { controller.handleRedo(); }

    public void selectRange(int start, int end) {
        textArea.requestFocus();
        textArea.selectRange(start, end);
        textArea.requestFollowCaret();
        synchronizeSelection();
    }
}
