
package com.texteditor.editor;

import com.texteditor.rope.Rope;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EditorHistoryTest {

    private Editor editor;
    private EditorController controller;
    private InMemoryClipboard clipboard;

    @BeforeEach
    void setUp() {
        editor = new Editor(new Rope("Hello World"));
        clipboard = new InMemoryClipboard();

        controller = new EditorController(editor, clipboard);
    }

    @Test
    void testUndoRedoInsertion() {
        controller.handleTextInput("!");

        assertEquals("!Hello World", editor.getText());
        assertTrue(controller.canUndo());

        controller.handleUndo();

        assertEquals("Hello World", editor.getText());
        assertEquals(0, editor.getCursorPosition());
        assertTrue(controller.canRedo());

        controller.handleRedo();

        assertEquals("!Hello World", editor.getText());
        assertEquals(1, editor.getCursorPosition());
    }

    @Test
    void testUndoRedoDeletion() {
        editor.setCursorPosition(5);

        controller.handleBackspace();

        assertEquals("Hell World", editor.getText());

        controller.handleUndo();

        assertEquals("Hello World", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        controller.handleRedo();

        assertEquals("Hell World", editor.getText());
    }

    @Test
    void testUndoReplacementRestoresSelection() {
        controller.handleSelection(0, 5);

        controller.handleTextInput("Goodbye");

        assertEquals("Goodbye World", editor.getText());

        controller.handleUndo();

        assertEquals("Hello World", editor.getText());
        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
        assertEquals(5, editor.getCursorPosition());

        controller.handleRedo();

        assertEquals("Goodbye World", editor.getText());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testCutCanBeUndone() {
        controller.handleSelection(0, 5);

        controller.handleCut();

        assertEquals(" World", editor.getText());

        controller.handleUndo();

        assertEquals("Hello World", editor.getText());
        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    @Test
    void testPasteCanBeUndone() {
        clipboard.writeText("ABC");

        controller.handlePaste();

        assertEquals("ABCHello World", editor.getText());

        controller.handleUndo();

        assertEquals("Hello World", editor.getText());
    }

    @Test
    void testNoOpDoesNotCreateHistory() {
        controller.handleTextInput("");
        controller.handleBackspace();

        controller.handleSelection(0, 5);
        controller.handleTextInput("Hello");

        assertFalse(controller.canUndo());
    }

    @Test
    void testNewEditClearsRedoHistory() {
        controller.handleTextInput("A");

        controller.handleUndo();

        assertTrue(controller.canRedo());

        controller.handleTextInput("B");

        assertFalse(controller.canRedo());
        assertEquals("BHello World", editor.getText());
    }

    @Test
    void testNoOpPreservesRedoHistory() {
        controller.handleTextInput("A");
        controller.handleUndo();

        controller.handleTextInput("");

        assertTrue(controller.canRedo());
    }

    @Test
    void testUndoRedoTriggerNotifications() {
        int[] notifications = {0};

        controller.addDocumentChangeListener(
                () -> notifications[0]++
        );

        controller.handleTextInput("A");
        controller.handleUndo();
        controller.handleRedo();

        assertEquals(3, notifications[0]);
    }

    @Test
    void testEmptyHistoryDoesNotNotify() {
        int[] notifications = {0};

        controller.addDocumentChangeListener(
                () -> notifications[0]++
        );

        controller.handleUndo();
        controller.handleRedo();

        assertEquals(0, notifications[0]);
    }

    @Test
    void testLoadingDocumentClearsHistory() {
        controller.handleTextInput("A");

        controller.handleLoadDocument("New document");

        assertEquals("New document", editor.getText());
        assertFalse(controller.canUndo());
        assertFalse(controller.canRedo());
    }

    @Test
    void testFailedOperationDoesNotCreateHistory() {
        Rope failingRope = new Rope("Hello World") {
            @Override
            public void insert(int index, String text) {
                throw new IndexOutOfBoundsException(
                        "Simulated insertion failure"
                );
            }
        };

        Editor failingEditor = new Editor(failingRope);

        EditorController failingController =
                new EditorController(failingEditor, clipboard);

        failingController.handleTextInput("A");

        assertFalse(failingController.canUndo());
        assertEquals("Hello World", failingEditor.getText());
    }
}
