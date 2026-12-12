package com.texteditor.editor;

import com.texteditor.rope.Rope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EditorTest {

    private Editor editor;

    @BeforeEach
    void setUp() {
        editor = new Editor(new Rope("Hello World"));
    }

    @Test
    void testInitialState() {
        assertEquals("Hello World", editor.getText());
        assertEquals(11, editor.getLength());
        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testInsertText() {
        editor.insertText("Hello");

        assertEquals("HelloHello World", editor.getText());
        assertEquals(5, editor.getCursorPosition());
    }

    @Test
    void testInsertTextAtCursorPosition() {
        editor.setCursorPosition(5);

        editor.insertText(" Beautiful");

        assertEquals("Hello Beautiful World", editor.getText());
        assertEquals(15, editor.getCursorPosition());
    }

    @Test
    void testDeleteText() {
        editor.deleteText(0, 6);

        assertEquals("World", editor.getText());
        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testReplaceText() {
        editor.replaceText(0, 5, "Goodbye");

        assertEquals("Goodbye World", editor.getText());
        assertEquals(7, editor.getCursorPosition());
    }

    @Test
    void testSetCursorPosition() {
        editor.setCursorPosition(5);

        assertEquals(5, editor.getCursorPosition());
    }

    @Test
    void testInvalidCursorPosition() {
        assertThrows(
                IllegalArgumentException.class,
                () -> editor.setCursorPosition(-1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> editor.setCursorPosition(12)
        );
    }

    @Test
    void testMoveCursorRight() {
        editor.moveCursorRight();

        assertEquals(1, editor.getCursorPosition());
    }

    @Test
    void testMoveCursorRightAtEnd() {
        editor.setCursorPosition(editor.getLength());

        editor.moveCursorRight();

        assertEquals(11, editor.getCursorPosition());
    }

    @Test
    void testMoveCursorToEnd() {
        editor.moveCursorToEnd();

        assertEquals(11, editor.getCursorPosition());
    }

    @Test
    void testSelectText() {
        editor.selectText(0, 5);

        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    @Test
    void testSelectAll() {
        editor.selectText(0, editor.getLength());

        assertEquals(0, editor.getSelectionStart());
        assertEquals(11, editor.getSelectionEnd());
        assertTrue(editor.hasSelection());
    }

    @Test
    void testInvalidSelection() {
        assertThrows(
                IllegalArgumentException.class,
                () -> editor.selectText(-1, 5)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> editor.selectText(2, 12)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> editor.selectText(7, 3)
        );
    }

    @Test
    void testInsertReplacesSelection() {
        editor.selectText(0, 5);

        editor.insertText("Goodbye");

        assertEquals("Goodbye World", editor.getText());
        assertEquals(7, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testClearSelection() {
        editor.selectText(0, 5);

        editor.clearSelection();

        assertFalse(editor.hasSelection());
        assertEquals(
                editor.getCursorPosition(),
                editor.getSelectionStart()
        );
    }

    //empty selection follows the cursor
    @Test
    void testCursorPositionUpdatesEmptySelection() {
        editor.setCursorPosition(5);

        assertFalse(editor.hasSelection());
        assertEquals(5, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    // moving the cursor explicitly clears the old selection
    @Test
    void testSetCursorPositionClearsSelection() {
        editor.selectText(0, 5);

        editor.setCursorPosition(11);

        assertEquals(11, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
        assertEquals(11, editor.getSelectionStart());
        assertEquals(11, editor.getSelectionEnd());
    }

    // simulate a realistic sequence of user actions
    @Test
    void testInsertAfterMovingCursorWithSelection() {
        editor.selectText(0, 5);
        editor.setCursorPosition(11);

        editor.insertText("!");

        assertEquals("Hello World!", editor.getText());
        assertEquals(12, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testMoveCursorLeftWithSelection() {
        editor.selectText(2, 7);

        editor.moveCursorLeft();

        assertEquals(2, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
        assertEquals(2, editor.getSelectionStart());
        assertEquals(2, editor.getSelectionEnd());
        assertEquals("Hello World", editor.getText());
    }

    @Test
    void testMoveCursorRightWithSelection() {
        editor.selectText(2, 7);

        editor.moveCursorRight();

        assertEquals(7, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
        assertEquals(7, editor.getSelectionStart());
        assertEquals(7, editor.getSelectionEnd());
        assertEquals("Hello World", editor.getText());
    }

    @Test
    void testMoveCursorLeftWithoutSelection() {
        editor.setCursorPosition(5);

        editor.moveCursorLeft();

        assertEquals(4, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
        assertEquals(4, editor.getSelectionStart());
        assertEquals(4, editor.getSelectionEnd());
    }

    @Test
    void testMoveCursorLeftAtStart() {
        editor.moveCursorLeft();

        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
        assertEquals("Hello World", editor.getText());
    }


    @Test
    void testNavigationInEmptyDocument() {
        Editor emptyEditor = new Editor(new Rope(""));

        emptyEditor.moveCursorLeft();
        emptyEditor.moveCursorRight();

        assertEquals(0, emptyEditor.getCursorPosition());
        assertFalse(emptyEditor.hasSelection());
        assertEquals("", emptyEditor.getText());
    }

    @Test
    void testEmptyInsertionDoesNotChangeEditor() {
        editor.setCursorPosition(5);

        editor.insertText("");

        assertEquals("Hello World", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }


    @Test
    void testEmptyDeletionPreservesEditorState() {
        editor.selectText(6, 11);

        editor.deleteText(3, 3);

        assertEquals("Hello World", editor.getText());
        assertEquals(11, editor.getCursorPosition());

        assertTrue(editor.hasSelection());
        assertEquals(6, editor.getSelectionStart());
        assertEquals(11, editor.getSelectionEnd());
    }

    @Test
    void testEmptyReplacementPreservesEditorState() {
        editor.selectText(6, 11);

        editor.replaceText(3, 3, "");

        assertEquals("Hello World", editor.getText());
        assertEquals(11, editor.getCursorPosition());

        assertTrue(editor.hasSelection());
        assertEquals(6, editor.getSelectionStart());
        assertEquals(11, editor.getSelectionEnd());
    }

    @Test
    void testIdenticalReplacementPreservesEditorState() {
        editor.selectText(6, 11);

        editor.replaceText(0, 5, "Hello");

        assertEquals("Hello World", editor.getText());
        assertEquals(11, editor.getCursorPosition());

        assertTrue(editor.hasSelection());
        assertEquals(6, editor.getSelectionStart());
        assertEquals(11, editor.getSelectionEnd());
    }

    @Test
    void testInvalidEmptyDeletionThrowsException() {
        editor.setCursorPosition(5);

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> editor.deleteText(20, 20)
        );

        assertEquals("Hello World", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testInvalidReplacementPreservesEditorState() {
        editor.selectText(6, 11);

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> editor.replaceText(0, 100, "ABC")
        );

        assertEquals("Hello World", editor.getText());
        assertEquals(11, editor.getCursorPosition());

        assertTrue(editor.hasSelection());
        assertEquals(6, editor.getSelectionStart());
        assertEquals(11, editor.getSelectionEnd());
    }

    @Test
    void testInsertionReturnsTrue() {
        editor.setCursorPosition(11);

        assertTrue(editor.insertText("!"));

        assertEquals("Hello World!", editor.getText());
    }

    @Test
    void testDeletionReturnsTrue() {
        assertTrue(editor.deleteText(0, 5));

        assertEquals(" World", editor.getText());
    }

    @Test
    void testReplacementReturnsTrue() {
        assertTrue(editor.replaceText(0, 5, "Salut"));

        assertEquals("Salut World", editor.getText());
    }

    @Test
    void testEmptyInsertionWithSelectionReturnsTrue() {
        editor.selectText(0, 5);

        assertTrue(editor.insertText(""));

        assertEquals(" World", editor.getText());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testGetSelectedText() {
        editor.selectText(0, 5);

        assertEquals("Hello", editor.getSelectedText());
    }

    @Test
    void testGetSelectedTextWithoutSelection() {
        editor.setCursorPosition(5);

        assertEquals("", editor.getSelectedText());
    }

    @Test
    void testGetSelectedTextInEmptyDocument() {
        Editor emptyEditor = new Editor(new Rope(""));

        assertEquals("", emptyEditor.getSelectedText());
    }

    @Test
    void testFailedReplacementPreservesEditorState() {
        Rope failingRope = new Rope("Hello World") {
            @Override
            public void replace(int start, int end, String text) {
                throw new IndexOutOfBoundsException(
                        "Simulated replacement failure"
                );
            }
        };

        Editor failingEditor = new Editor(failingRope);

        failingEditor.selectText(6, 11);

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> failingEditor.insertText("Universe")
        );

        assertAll(
                () -> assertEquals("Hello World", failingEditor.getText()),
                () -> assertEquals(11, failingEditor.getCursorPosition()),
                () -> assertTrue(failingEditor.hasSelection()),
                () -> assertEquals(6, failingEditor.getSelectionStart()),
                () -> assertEquals(11, failingEditor.getSelectionEnd()),
                () -> assertTrue(
                        failingEditor.getCursorPosition()
                                <= failingEditor.getLength()
                )
        );
    }


}