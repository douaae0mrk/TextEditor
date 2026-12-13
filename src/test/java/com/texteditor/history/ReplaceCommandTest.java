package com.texteditor.history;

import com.texteditor.editor.Editor;
import com.texteditor.rope.Rope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReplaceCommandTest {

    private Editor editor;

    @BeforeEach
    void setUp() {
        editor = new Editor(new Rope("HelloWorld"));
        editor.setCursorPosition(5);
        editor.clearSelection();
    }

    @Test
    void testConstructorDoesNotModifyDocument() {
        new ReplaceCommand(editor, 5, 10, "Java");

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testExecute() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();

        assertEquals("HelloJava", editor.getText());
        assertEquals(9, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testUndo() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();
        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testRedo() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();
        command.undo();
        command.redo();

        assertEquals("HelloJava", editor.getText());
        assertEquals(9, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testReplacementWithLongerText() {
        Command command =
                new ReplaceCommand(editor, 0, 5, "Welcome");

        command.execute();

        assertEquals("WelcomeWorld", editor.getText());
        assertEquals(7, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        command.redo();

        assertEquals("WelcomeWorld", editor.getText());
    }

    @Test
    void testReplacementWithShorterText() {
        Command command =
                new ReplaceCommand(editor, 0, 5, "Hi");

        command.execute();

        assertEquals("HiWorld", editor.getText());
        assertEquals(2, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        command.redo();

        assertEquals("HiWorld", editor.getText());
    }

    @Test
    void testReplacementWithEqualLengthText() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "There");

        command.execute();

        assertEquals("HelloThere", editor.getText());
        assertEquals(10, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());

        command.redo();

        assertEquals("HelloThere", editor.getText());
    }

    @Test
    void testReplacementWithEmptyText() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "");

        command.execute();

        assertEquals("Hello", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());

        command.redo();

        assertEquals("Hello", editor.getText());
    }

    @Test
    void testReplacementOfEmptyRange() {
        Command command =
                new ReplaceCommand(editor, 5, 5, "Java");

        command.execute();

        assertEquals("HelloJavaWorld", editor.getText());
        assertEquals(9, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        command.redo();

        assertEquals("HelloJavaWorld", editor.getText());
    }

    @Test
    void testReplacementWithWhitespace() {
        Command command =
                new ReplaceCommand(editor, 5, 5, " \t\n");

        command.execute();

        assertEquals("Hello \t\nWorld", editor.getText());
        assertEquals(8, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testReplacementWithUnicode() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "café");

        command.execute();

        assertEquals("Hellocafé", editor.getText());
        assertEquals(9, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());

        command.redo();

        assertEquals("Hellocafé", editor.getText());
    }

    @Test
    void testReplaceEntireDocument() {
        Command command =
                new ReplaceCommand(editor, 0, 10, "Java");

        command.execute();

        assertEquals("Java", editor.getText());
        assertEquals(4, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        command.redo();

        assertEquals("Java", editor.getText());
    }

    @Test
    void testReplaceEntireDocumentWithEmptyText() {
        Command command =
                new ReplaceCommand(editor, 0, 10, "");

        command.execute();

        assertEquals("", editor.getText());
        assertEquals(0, editor.getLength());
        assertEquals(0, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());

        command.redo();

        assertEquals("", editor.getText());
    }

    @Test
    void testReplacementInEmptyDocument() {
        Editor emptyEditor = new Editor(new Rope());

        Command command =
                new ReplaceCommand(emptyEditor, 0, 0, "Java");

        command.execute();

        assertEquals("Java", emptyEditor.getText());
        assertEquals(4, emptyEditor.getCursorPosition());

        command.undo();

        assertEquals("", emptyEditor.getText());
        assertEquals(0, emptyEditor.getCursorPosition());

        command.redo();

        assertEquals("Java", emptyEditor.getText());
    }

    @Test
    void testInsertionAtEndUsingEmptyRange() {
        Command command =
                new ReplaceCommand(editor, 10, 10, "!");

        command.execute();

        assertEquals("HelloWorld!", editor.getText());
        assertEquals(11, editor.getCursorPosition());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
    }

    @Test
    void testUndoRestoresOriginalSelection() {
        editor.selectText(5, 10);

        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();

        assertEquals("HelloJava", editor.getText());
        assertFalse(editor.hasSelection());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertTrue(editor.hasSelection());
        assertEquals(5, editor.getSelectionStart());
        assertEquals(10, editor.getSelectionEnd());
        assertEquals(10, editor.getCursorPosition());
    }

    @Test
    void testUndoRestoresIndependentCursorAndSelection() {
        editor.selectText(0, 5);
        editor.setCursorPosition(2);

        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();
        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
        assertEquals(2, editor.getCursorPosition());
    }

    @Test
    void testUndoAfterCursorMovement() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();

        editor.setCursorPosition(0);

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
        assertEquals(5, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    @Test
    void testUndoWithNewActiveSelection() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();

        editor.selectText(0, 3);

        command.undo();

        assertEquals("HelloWorld", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testRedoWithNewActiveSelection() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();
        command.undo();

        editor.selectText(0, 5);

        command.redo();

        assertEquals("HelloJava", editor.getText());
        assertEquals(9, editor.getCursorPosition());
        assertFalse(editor.hasSelection());
    }

    @Test
    void testMultipleUndoRedoCycles() {
        editor.selectText(5, 10);

        Command command =
                new ReplaceCommand(editor, 5, 10, "Everyone");

        command.execute();

        for (int i = 0; i < 10; i++) {
            command.undo();

            assertEquals("HelloWorld", editor.getText());
            assertEquals(10, editor.getCursorPosition());
            assertEquals(5, editor.getSelectionStart());
            assertEquals(10, editor.getSelectionEnd());
            assertTrue(editor.hasSelection());

            command.redo();

            assertEquals("HelloEveryone", editor.getText());
            assertEquals(13, editor.getCursorPosition());
            assertFalse(editor.hasSelection());
        }
    }

    @Test
    void testInformationCapturedDuringExecute() {
        Command command =
                new ReplaceCommand(editor, 0, 5, "Hi");

        editor.replaceText(0, 5, "Java!");
        editor.selectText(5, 10);

        command.execute();

        assertEquals("HiWorld", editor.getText());

        command.undo();

        assertEquals("Java!World", editor.getText());
        assertEquals(10, editor.getCursorPosition());
        assertEquals(5, editor.getSelectionStart());
        assertEquals(10, editor.getSelectionEnd());
        assertTrue(editor.hasSelection());
    }

    @Test
    void testNullEditor() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ReplaceCommand(null, 0, 5, "Java")
        );

        assertEquals(
                "Editor cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void testNullReplacementText() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ReplaceCommand(editor, 0, 5, null)
        );

        assertEquals(
                "Text cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void testInvalidRanges() {
        int[][] invalidRanges = {
                {-1, 5},
                {5, 2},
                {0, 11},
                {11, 11},
                {0, -1}
        };

        for (int[] range : invalidRanges) {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new ReplaceCommand(
                            editor, range[0], range[1], "Java"
                    )
            );

            assertEquals(
                    "Invalid replacement range",
                    exception.getMessage()
            );
        }

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testEmptyRangeWithEmptyReplacement() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ReplaceCommand(editor, 5, 5, "")
        );

        assertEquals(
                "Replacement cannot be empty for an empty range",
                exception.getMessage()
        );

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testRangeBecomesInvalidBeforeExecution() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        editor.deleteText(5, 10);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                command::execute
        );

        assertEquals(
                "Invalid replacement range",
                exception.getMessage()
        );

        assertEquals("Hello", editor.getText());

        // Restore the document and retry.
        editor.replaceText(5, 5, "World");

        command.execute();

        assertEquals("HelloJava", editor.getText());

        command.undo();

        assertEquals("HelloWorld", editor.getText());
    }

    @Test
    void testExecuteTwice() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        command.execute();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::execute
        );

        assertEquals(
                "Command has already been executed",
                exception.getMessage()
        );

        assertEquals("HelloJava", editor.getText());
    }

    @Test
    void testExecuteAfterUndo() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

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
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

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
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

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
    void testInvalidRedoTransitions() {
        Command command =
                new ReplaceCommand(editor, 5, 10, "Java");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                command::redo
        );

        assertEquals(
                "Command is not in undone state",
                exception.getMessage()
        );

        assertEquals("HelloWorld", editor.getText());

        command.execute();

        exception = assertThrows(
                IllegalStateException.class,
                command::redo
        );

        assertEquals(
                "Command is not in undone state",
                exception.getMessage()
        );

        assertEquals("HelloJava", editor.getText());

        command.undo();
        command.redo();

        exception = assertThrows(
                IllegalStateException.class,
                command::redo
        );

        assertEquals(
                "Command is not in undone state",
                exception.getMessage()
        );

        assertEquals("HelloJava", editor.getText());
    }
}
