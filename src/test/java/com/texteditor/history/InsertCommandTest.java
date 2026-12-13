package com.texteditor.history;

import com.texteditor.editor.Editor;
import com.texteditor.rope.Rope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InsertCommandTest {

    private Editor editor;

    @BeforeEach
    void setUp() {
        editor = new Editor(new Rope("HelloWorld"));
        editor.setCursorPosition(5);
        editor.clearSelection();
    }

    @Test
    void testConstructorDoesNotModifyDocument() {
        new InsertCommand(editor, "Java");

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testExecute() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();

        assertEquals("HelloJavaWorld", editor.getText());
        assertEquals(9, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testUndo() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();
        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testRedo() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();
        command.undo();
        command.redo();

        assertEquals("HelloJavaWorld", editor.getText());
        assertEquals(9, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testInsertionPositionCapturedDuringExecute() {
        Command command = new InsertCommand(editor, "Java");

        editor.setCursorPosition(0);

        command.execute();

        assertEquals("JavaHelloWorld", editor.getText());
        assertEquals(4, editor.getCursorPosition());
    }

    @Test
    void testUndoAfterCursorMovement() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();

        editor.setCursorPosition(2);

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
    }

    @Test
    void testUndoWithActiveSelection() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();

        editor.selectText(0, 3);

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testRedoAfterCursorMovement() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();
        command.undo();

        editor.setCursorPosition(0);

        command.redo();

        assertEquals("HelloJavaWorld", editor.getText());
        assertEquals(9, editor.getCursorPosition());
    }

    @Test
    void testRedoWithActiveSelection() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();
        command.undo();

        editor.selectText(0, 5);

        command.redo();

        assertEquals("HelloJavaWorld", editor.getText());
        assertEquals(9, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testMultipleUndoRedoCycles() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();

        for (int i = 0; i < 10; i++) {
            command.undo();

            assertEquals("HelloWorld", editor.getText());
            assertEquals(5, editor.getCursorPosition());

            command.redo();

            assertEquals("HelloJavaWorld", editor.getText());
            assertEquals(9, editor.getCursorPosition());
        }
    }

    @Test
    void testInsertionAtBeginning() {
        editor.setCursorPosition(0);

        Command command = new InsertCommand(editor, "Java");

        command.execute();

        assertEquals("JavaHelloWorld", editor.getText());
        assertEquals(4, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(0, editor.getCursorPosition());
    }

    @Test
    void testInsertionAtEnd() {
        editor.setCursorPosition(editor.getLength());

        Command command = new InsertCommand(editor, "Java");

        command.execute();

        assertEquals("HelloWorldJava", editor.getText());
        assertEquals(14, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(10, editor.getCursorPosition());
    }

    @Test
    void testInsertionIntoEmptyDocument() {
        Editor emptyEditor = new Editor(new Rope());

        Command command = new InsertCommand(emptyEditor, "Java");

        command.execute();

        assertEquals("Java", emptyEditor.getText());
        assertEquals(4, emptyEditor.getCursorPosition());

        command.undo();

        assertEquals("", emptyEditor.getText());
        assertEquals(0, emptyEditor.getCursorPosition());

        command.redo();

        assertEquals("Java", emptyEditor.getText());
        assertEquals(4, emptyEditor.getCursorPosition());
    }

    @Test
    void testInsertSpace() {
        Command command = new InsertCommand(editor, " ");

        command.execute();

        assertEquals("Hello World", editor.getText());
        assertEquals(6, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testInsertNewline() {
        Command command = new InsertCommand(editor, "\n");

        command.execute();

        assertEquals("Hello\nWorld", editor.getText());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testInsertTab() {
        Command command = new InsertCommand(editor, "\t");

        command.execute();

        assertEquals("Hello\tWorld", editor.getText());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testInsertUnicodeText() {
        Command command = new InsertCommand(editor, "café");

        command.execute();

        assertEquals("HellocaféWorld", editor.getText());
        assertEquals(9, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testNullEditor() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new InsertCommand(null, "Java")
        );

        assertEquals(
                "Editor cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void testNullText() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new InsertCommand(editor, null)
        );

        assertEquals(
                "Text cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void testEmptyText() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new InsertCommand(editor, "")
        );

        assertEquals(
                "Text cannot be empty",
                exception.getMessage()
        );
    }

    @Test
    void testExecuteWithActiveSelection() {
        editor.selectText(0, 5);

        Command command = new InsertCommand(editor, "Java");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::execute
        );

        assertEquals(
                "Cannot insert text with an active selection",
                exception.getMessage()
        );

        assertEquals("HelloWorld", editor.getText());
        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    @Test
    void testExecuteAfterRejectedSelection() {
        editor.selectText(0, 5);

        Command command = new InsertCommand(editor, "Java");

        assertThrows(
                IllegalStateException.class,
                command::execute
        );

        editor.clearSelection();

        command.execute();

        assertEquals("HelloJavaWorld", editor.getText());
    }

    @Test
    void testExecuteTwice() {
        Command command = new InsertCommand(editor, "Java");

        command.execute();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::execute
        );

        assertEquals(
                "Command has already been executed",
                exception.getMessage()
        );

        assertEquals("HelloJavaWorld", editor.getText());
    }

    @Test
    void testExecuteAfterUndo() {
        Command command = new InsertCommand(editor, "Java");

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
        Command command = new InsertCommand(editor, "Java");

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
        Command command = new InsertCommand(editor, "Java");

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
        Command command = new InsertCommand(editor, "Java");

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
        Command command = new InsertCommand(editor, "Java");

        command.execute();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::redo
        );

        assertEquals(
                "Command is not in undone state",
                exception.getMessage()
        );

        assertEquals("HelloJavaWorld", editor.getText());
    }

    @Test
    void testRedoTwice() {
        Command command = new InsertCommand(editor, "Java");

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

        assertEquals("HelloJavaWorld", editor.getText());
    }
}
