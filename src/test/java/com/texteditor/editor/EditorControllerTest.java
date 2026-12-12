
package com.texteditor.editor;

import com.texteditor.rope.Rope;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EditorControllerTest {

    private Editor editor;
    private EditorController controller;
    private InMemoryClipboard clipboard;

    @BeforeEach
    void setUp() {
        editor = new Editor(new Rope("Hello World"));
        clipboard = new InMemoryClipboard();

        controller = new EditorController(editor, clipboard);
    }

    // --------------------------------------------------
    // Text input tests
    // --------------------------------------------------

    @Test
    void testHandleTextInput() {
        controller.handleTextInput("Hello");

        assertEquals("HelloHello World", editor.getText());
        assertEquals(5, editor.getCursorPosition());
    }

    @Test
    void testHandleTextInputReplacesSelection() {
        controller.handleSelection(0, 5);

        controller.handleTextInput("Goodbye");

        assertEquals("Goodbye World", editor.getText());
        assertEquals(7, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    // --------------------------------------------------
    // Backspace tests
    // --------------------------------------------------

    @Test
    void testHandleBackspace() {
        editor.setCursorPosition(3);

        controller.handleBackspace();

        assertEquals("Helo World", editor.getText());
        assertEquals(2, editor.getCursorPosition());
    }

    @Test
    void testHandleBackspaceWithSelection() {
        controller.handleSelection(0, 5);

        controller.handleBackspace();

        assertEquals(" World", editor.getText());
        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testHandleBackspaceAtStart() {
        editor.setCursorPosition(0);

        controller.handleBackspace();

        assertEquals("Hello World", editor.getText());
        assertEquals(0, editor.getCursorPosition());
    }

    // --------------------------------------------------
    // Delete tests
    // --------------------------------------------------

    @Test
    void testHandleDelete() {
        editor.setCursorPosition(2);

        controller.handleDelete();

        assertEquals("Helo World", editor.getText());
        assertEquals(2, editor.getCursorPosition());
    }

    @Test
    void testHandleDeleteWithSelection() {
        controller.handleSelection(0, 5);

        controller.handleDelete();

        assertEquals(" World", editor.getText());
        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testHandleDeleteAtEnd() {
        editor.moveCursorToEnd();

        controller.handleDelete();

        assertEquals("Hello World", editor.getText());
        assertEquals(11, editor.getCursorPosition());
    }

    // --------------------------------------------------
    // Navigation tests
    // --------------------------------------------------

    @Test
    void testHandleArrowLeft() {
        editor.setCursorPosition(5);

        controller.handleArrowLeft();

        assertEquals(4, editor.getCursorPosition());
    }

    @Test
    void testHandleArrowLeftAtStart() {
        controller.handleArrowLeft();

        assertEquals(0, editor.getCursorPosition());
    }

    @Test
    void testHandleArrowRight() {
        controller.handleArrowRight();

        assertEquals(1, editor.getCursorPosition());
    }

    @Test
    void testHandleArrowRightAtEnd() {
        editor.moveCursorToEnd();

        controller.handleArrowRight();

        assertEquals(11, editor.getCursorPosition());
    }

    @Test
    void testHandleHome() {
        editor.setCursorPosition(7);

        controller.handleHome();

        assertEquals(0, editor.getCursorPosition());
    }

    @Test
    void testHandleEnd() {
        editor.setCursorPosition(2);

        controller.handleEnd();

        assertEquals(11, editor.getCursorPosition());
    }

    // --------------------------------------------------
    // Selection tests
    // --------------------------------------------------

    @Test
    void testHandleSelection() {
        controller.handleSelection(2, 7);

        assertTrue(editor.hasSelection());
        assertEquals(2, editor.getSelectionStart());
        assertEquals(7, editor.getSelectionEnd());
    }

    @Test
    void testHandleInvalidSelection() {
        editor.selectText(0, 5);

        assertDoesNotThrow(
                () -> controller.handleSelection(2, 15)
        );

        assertEquals("Hello World", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    @Test
    void testHandleSelectAll() {
        controller.handleSelectAll();

        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(11, editor.getSelectionEnd());
    }

    @Test
    void testHandleClearSelection() {
        controller.handleSelection(2, 7);

        controller.handleClearSelection();

        assertFalse(editor.hasSelection());

        assertEquals(
                editor.getCursorPosition(),
                editor.getSelectionStart()
        );

        assertEquals(
                editor.getCursorPosition(),
                editor.getSelectionEnd()
        );
    }

    // --------------------------------------------------
    // Copy tests
    // --------------------------------------------------

    @Test
    void testHandleCopy() {
        controller.handleSelection(0, 5);

        controller.handleCopy();

        assertEquals("Hello", clipboard.readText().orElseThrow());
        assertEquals("Hello World", editor.getText());

        assertEquals(5, editor.getCursorPosition());
        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    @Test
    void testHandleCopyWithoutSelection() {
        clipboard.writeText("Previous content");

        controller.handleCopy();

        assertEquals("Hello World", editor.getText());

        assertEquals(
                "Previous content",
                clipboard.readText().orElseThrow()
        );

        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    // --------------------------------------------------
    // Cut tests
    // --------------------------------------------------

    @Test
    void testHandleCut() {
        controller.handleSelection(0, 5);

        controller.handleCut();

        assertEquals("Hello", clipboard.readText().orElseThrow());
        assertEquals(" World", editor.getText());
        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testHandleCutWithoutSelection() {
        clipboard.writeText("Previous content");

        controller.handleCut();

        assertEquals("Hello World", editor.getText());

        assertEquals(
                "Previous content",
                clipboard.readText().orElseThrow()
        );

        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    // --------------------------------------------------
    // Paste tests
    // --------------------------------------------------

    @Test
    void testHandlePaste() {
        clipboard.writeText("Goodbye");

        editor.setCursorPosition(5);

        controller.handlePaste();

        assertEquals("HelloGoodbye World", editor.getText());
        assertEquals(12, editor.getCursorPosition());
    }

    @Test
    void testHandlePasteReplacesSelection() {
        clipboard.writeText("Goodbye");

        controller.handleSelection(0, 5);

        controller.handlePaste();

        assertEquals("Goodbye World", editor.getText());
        assertEquals(7, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testHandlePasteWithoutString() {
        clipboard.clear();

        String originalText = editor.getText();

        controller.handlePaste();

        assertEquals(originalText, editor.getText());
        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    // --------------------------------------------------
    // Exception handling tests
    // --------------------------------------------------

    @Test
    void testHandleTextInputWhenRopeThrowsException() {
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

        assertDoesNotThrow(
                () -> failingController.handleTextInput("!")
        );

        assertEquals("Hello World", failingEditor.getText());
        assertEquals(0, failingEditor.getCursorPosition());
        assertFalse(failingEditor.hasSelection());
    }
}
