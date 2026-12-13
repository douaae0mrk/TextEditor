package com.texteditor.history;

import com.texteditor.editor.Editor;
import com.texteditor.rope.Rope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeleteCommandTest {

    private Editor editor;

    @BeforeEach
    void setUp() {
        editor = new Editor(new Rope("HelloWorld"));
        editor.setCursorPosition(5);
        editor.clearSelection();
    }

    @Test
    void testConstructorDoesNotModifyDocument() {
        new DeleteCommand(editor, 2, 5);

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testExecute() {
        Command command = new DeleteCommand(editor, 2, 5);

        command.execute();

        assertEquals("HeWorld", editor.getText());
        assertEquals(2, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testUndoBackspace() {
        Command command = new DeleteCommand(editor, 4, 5);

        command.execute();

        assertEquals("HellWorld", editor.getText());
        assertEquals(4, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
        assertEquals(5, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    @Test
    void testUndoDeleteKey() {
        Command command = new DeleteCommand(editor, 5, 6);

        command.execute();

        assertEquals("Helloorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testUndoRestoresSelection() {
        editor.selectText(5, 10);

        Command command = new DeleteCommand(editor, 5, 10);

        command.execute();

        assertEquals("Hello", editor.getText());
        assertFalse(editor.hasSelection());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertTrue(editor.hasSelection());
        assertEquals(5, editor.getSelectionStart());
        assertEquals(10, editor.getSelectionEnd());
        assertEquals(10, editor.getCursorPosition());
    }

    @Test
    void testSelectionDifferentFromDeletionRange() {
        editor.selectText(0, 2);
        editor.setCursorPosition(1);

        Command command = new DeleteCommand(editor, 5, 8);

        command.execute();

        assertEquals("Hellold", editor.getText());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(2, editor.getSelectionEnd());
        assertEquals(1, editor.getCursorPosition());
    }

    @Test
    void testUndoWithNewActiveSelection() {
        Command command = new DeleteCommand(editor, 2, 5);

        command.execute();

        editor.selectText(0, 2);

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testRedoWithNewActiveSelection() {
        Command command = new DeleteCommand(editor, 2, 5);

        command.execute();
        command.undo();

        editor.selectText(5, 10);

        command.redo();

        assertEquals("HeWorld", editor.getText());
        assertEquals(2, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testMultipleUndoRedoCycles() {
        editor.selectText(5, 10);

        Command command = new DeleteCommand(editor, 5, 10);

        command.execute();

        for (int i = 0; i < 10; i++) {
            command.undo();

            assertEquals("HelloWorld", editor.getText());
            assertEquals(10, editor.getCursorPosition());
            assertEquals(5, editor.getSelectionStart());
            assertEquals(10, editor.getSelectionEnd());
            assertTrue(editor.hasSelection());

            command.redo();

            assertEquals("Hello", editor.getText());
            assertEquals(5, editor.getCursorPosition());
            assertFalse(editor.hasSelection());
        }
    }

    @Test
    void testDeleteBeginning() {
        Command command = new DeleteCommand(editor, 0, 5);

        command.execute();

        assertEquals("World", editor.getText());
        assertEquals(0, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
    }

    @Test
    void testDeleteEnding() {
        Command command = new DeleteCommand(editor, 5, 10);

        command.execute();

        assertEquals("Hello", editor.getText());

        command.undo();

        assertEquals("HelloWorld", editor.getText());

        command.redo();

        assertEquals("Hello", editor.getText());
    }

    @Test
    void testDeleteEntireDocument() {
        editor.selectText(0, 10);

        Command command = new DeleteCommand(editor, 0, 10);

        command.execute();

        assertEquals("", editor.getText());
        assertEquals(0, editor.getLength());
        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(10, editor.getCursorPosition());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(10, editor.getSelectionEnd());

        command.redo();

        assertEquals("", editor.getText());
        assertEquals(0, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testDeleteWhitespaceAndUnicode() {
        String original = "A \t\ncafé B";

        Editor specialEditor = new Editor(new Rope(original));

        Command command = new DeleteCommand(
                specialEditor, 1, 8
        );

        command.execute();

        assertEquals("A B", specialEditor.getText());

        command.undo();

        assertEquals(original, specialEditor.getText());

        command.redo();

        assertEquals("A B", specialEditor.getText());
    }

    @Test
    void testInformationCapturedDuringExecute() {
        Command command = new DeleteCommand(editor, 0, 5);

        editor.replaceText(0, 5, "Java!");
        editor.selectText(5, 10);

        command.execute();

        assertEquals("World", editor.getText());

        command.undo();

        assertEquals("Java!World", editor.getText());
        assertEquals(10, editor.getCursorPosition());
        assertEquals(5, editor.getSelectionStart());
        assertEquals(10, editor.getSelectionEnd());
    }

    @Test
    void testNullEditor() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new DeleteCommand(null, 0, 5)
        );

        assertEquals(
                "Editor cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void testInvalidRanges() {
        int[][] invalidRanges = {
                {-1, 5},
                {5, 2},
                {5, 5},
                {0, 11},
                {11, 12},
                {0, -1},
                {0, 0}
        };

        for (int[] range : invalidRanges) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new DeleteCommand(
                            editor, range[0], range[1]
                    )
            );

            assertEquals(
                    "Invalid deletion range",
                    exception.getMessage()
            );
        }

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testRangeBecomesInvalidBeforeExecution() {
        Command command = new DeleteCommand(editor, 5, 10);

        editor.deleteText(5, 10);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                command::execute
        );

        assertEquals(
                "Invalid deletion range",
                exception.getMessage()
        );

        assertEquals("Hello", editor.getText());

        // Restore the document and retry.
        editor.replaceText(5, 5, "World");

        command.execute();

        assertEquals("Hello", editor.getText());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testExecuteTwice() {
        Command command = new DeleteCommand(editor, 2, 5);

        command.execute();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::execute
        );

        assertEquals(
                "Command has already been executed",
                exception.getMessage()
        );

        assertEquals("HeWorld", editor.getText());
    }

    @Test
    void testExecuteAfterUndo() {
        Command command = new DeleteCommand(editor, 2, 5);

        command.execute();
        command.undo();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::execute
        );

        assertEquals(
                "Command has already been executed",
                exception.getMessage()
        );

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testUndoBeforeExecute() {
        Command command = new DeleteCommand(editor, 2, 5);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::undo
        );

        assertEquals(
                "Command is not in executed state",
                exception.getMessage()
        );

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testUndoTwice() {
        Command command = new DeleteCommand(editor, 2, 5);

        command.execute();
        command.undo();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::undo
        );

        assertEquals(
                "Command is not in executed state",
                exception.getMessage()
        );

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testRedoBeforeExecute() {
        Command command = new DeleteCommand(editor, 2, 5);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::redo
        );

        assertEquals(
                "Command is not in undone state",
                exception.getMessage()
        );

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testRedoBeforeUndo() {
        Command command = new DeleteCommand(editor, 2, 5);

        command.execute();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::redo
        );

        assertEquals(
                "Command is not in undone state",
                exception.getMessage()
        );

        assertEquals("HeWorld", editor.getText());
    }

    @Test
    void testRedoTwice() {
        Command command = new DeleteCommand(editor, 2, 5);

        command.execute();
        command.undo();
        command.redo();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::redo
        );

        assertEquals(
                "Command is not in undone state",
                exception.getMessage()
        );

        assertEquals("HeWorld", editor.getText());
    }
}
