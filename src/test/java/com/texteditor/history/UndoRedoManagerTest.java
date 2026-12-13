package com.texteditor.history;

import com.texteditor.editor.Editor;
import com.texteditor.rope.Rope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

class UndoRedoManagerTest {

    private Editor editor;
    private UndoRedoManager manager;

    @BeforeEach
    void setUp() {
        editor = new Editor(new Rope());
        manager = new UndoRedoManager();
    }

    @Test
    void testInitialState() {
        assertHistory(0, 0);
        assertEquals("", editor.getText());
    }

    @Test
    void testUndoAndRedoWithEmptyHistory() {
        manager.undo();
        manager.redo();

        assertHistory(0, 0);
        assertEquals("", editor.getText());
    }

    @Test
    void testExecuteInsertCommand() {
        manager.execute(new InsertCommand(editor, "Hello"));

        assertEquals("Hello", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertHistory(1, 0);
    }

    @Test
    void testExecuteDeleteCommand() {
        manager.execute(
                new InsertCommand(editor, "HelloWorld")
        );

        manager.execute(
                new DeleteCommand(editor, 5, 10)
        );

        assertEquals("Hello", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertHistory(2, 0);
    }

    @Test
    void testExecuteReplaceCommand() {
        manager.execute(
                new InsertCommand(editor, "HelloWorld")
        );

        manager.execute(
                new ReplaceCommand(editor, 5, 10, "Java")
        );

        assertEquals("HelloJava", editor.getText());
        assertEquals(9, editor.getCursorPosition());
        assertHistory(2, 0);
    }

    @Test
    void testUndo() {
        manager.execute(new InsertCommand(editor, "Hello"));

        manager.undo();

        assertEquals("", editor.getText());
        assertEquals(0, editor.getCursorPosition());
        assertHistory(0, 1);
    }

    @Test
    void testRedoWhenUndoStackIsEmpty() {
        manager.execute(new InsertCommand(editor, "Hello"));

        manager.undo();

        assertHistory(0, 1);

        manager.redo();

        assertEquals("Hello", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertHistory(1, 0);
    }

    @Test
    void testMixedCommandsUndoAndRedo() {
        manager.execute(
                new InsertCommand(editor, "HelloWorld")
        );

        manager.execute(
                new ReplaceCommand(editor, 5, 10, "Java")
        );

        manager.execute(
                new DeleteCommand(editor, 0, 5)
        );

        assertEquals("Java", editor.getText());
        assertHistory(3, 0);

        manager.undo();

        assertEquals("HelloJava", editor.getText());
        assertHistory(2, 1);

        manager.undo();

        assertEquals("HelloWorld", editor.getText());
        assertHistory(1, 2);

        manager.undo();

        assertEquals("", editor.getText());
        assertHistory(0, 3);

        manager.redo();

        assertEquals("HelloWorld", editor.getText());
        assertHistory(1, 2);

        manager.redo();

        assertEquals("HelloJava", editor.getText());
        assertHistory(2, 1);

        manager.redo();

        assertEquals("Java", editor.getText());
        assertHistory(3, 0);
    }

    @Test
    void testUndoUsesLifoOrder() {
        manager.execute(new InsertCommand(editor, "A"));
        manager.execute(new InsertCommand(editor, "B"));
        manager.execute(new InsertCommand(editor, "C"));

        assertEquals("ABC", editor.getText());

        manager.undo();
        assertEquals("AB", editor.getText());

        manager.undo();
        assertEquals("A", editor.getText());

        manager.undo();
        assertEquals("", editor.getText());

        assertHistory(0, 3);

        // Extra undo must do nothing.
        manager.undo();

        assertEquals("", editor.getText());
        assertHistory(0, 3);
    }

    @Test
    void testRedoUsesCorrectOrder() {
        manager.execute(new InsertCommand(editor, "A"));
        manager.execute(new InsertCommand(editor, "B"));
        manager.execute(new InsertCommand(editor, "C"));

        manager.undo();
        manager.undo();
        manager.undo();

        manager.redo();
        assertEquals("A", editor.getText());

        manager.redo();
        assertEquals("AB", editor.getText());

        manager.redo();
        assertEquals("ABC", editor.getText());

        assertHistory(3, 0);

        // Extra redo must do nothing.
        manager.redo();

        assertEquals("ABC", editor.getText());
        assertHistory(3, 0);
    }

    @Test
    void testNewCommandClearsRedoHistory() {
        manager.execute(new InsertCommand(editor, "A"));
        manager.execute(new InsertCommand(editor, "B"));
        manager.execute(new InsertCommand(editor, "C"));

        manager.undo();
        manager.undo();

        assertEquals("A", editor.getText());
        assertHistory(1, 2);

        manager.execute(new InsertCommand(editor, "D"));

        assertEquals("AD", editor.getText());
        assertHistory(2, 0);

        manager.redo();

        assertEquals("AD", editor.getText());
        assertHistory(2, 0);

        manager.undo();

        assertEquals("A", editor.getText());
        assertHistory(1, 1);

        manager.redo();

        assertEquals("AD", editor.getText());
        assertHistory(2, 0);
    }

    @Test
    void testRedoPreservesRemainingRedoHistory() {
        manager.execute(new InsertCommand(editor, "A"));
        manager.execute(new InsertCommand(editor, "B"));
        manager.execute(new InsertCommand(editor, "C"));

        manager.undo();
        manager.undo();

        assertHistory(1, 2);

        manager.redo();

        assertEquals("AB", editor.getText());
        assertHistory(2, 1);

        manager.redo();

        assertEquals("ABC", editor.getText());
        assertHistory(3, 0);
    }

    @Test
    void testMultipleUndoRedoCycles() {
        manager.execute(new InsertCommand(editor, "Java"));

        for (int i = 0; i < 10; i++) {
            manager.undo();

            assertEquals("", editor.getText());
            assertHistory(0, 1);

            manager.redo();

            assertEquals("Java", editor.getText());
            assertHistory(1, 0);
        }
    }

    @Test
    void testClearPreservesDocumentAndEditorState() {
        manager.execute(
                new InsertCommand(editor, "Hello")
        );

        manager.execute(
                new InsertCommand(editor, "World")
        );

        manager.undo();

        editor.selectText(0, 3);

        assertHistory(1, 1);

        manager.clear();

        assertHistory(0, 0);
        assertEquals("Hello", editor.getText());
        assertEquals(3, editor.getCursorPosition());
        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(3, editor.getSelectionEnd());

        manager.undo();
        manager.redo();

        assertEquals("Hello", editor.getText());
        assertHistory(0, 0);
    }

    @Test
    void testClearEmptyHistoryAndReuseManager() {
        manager.clear();

        assertHistory(0, 0);

        manager.execute(new InsertCommand(editor, "Java"));

        assertEquals("Java", editor.getText());
        assertHistory(1, 0);

        manager.clear();

        manager.execute(new InsertCommand(editor, "!"));

        assertEquals("Java!", editor.getText());
        assertHistory(1, 0);

        manager.undo();

        assertEquals("Java", editor.getText());
        assertHistory(0, 1);
    }

    @Test
    void testNullCommandPreservesHistory() {
        manager.execute(new InsertCommand(editor, "A"));
        manager.execute(new InsertCommand(editor, "B"));

        manager.undo();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> manager.execute(null)
        );

        assertEquals(
                "Command cannot be null",
                exception.getMessage()
        );

        assertEquals("A", editor.getText());
        assertHistory(1, 1);

        manager.redo();

        assertEquals("AB", editor.getText());
        assertHistory(2, 0);
    }

    @Test
    void testFailedExecutePreservesBothStacks() {
        manager.execute(new InsertCommand(editor, "A"));
        manager.execute(new InsertCommand(editor, "B"));

        manager.undo();

        FailingCommand failingCommand = new FailingCommand(
                new InsertCommand(editor, "X")
        );

        failingCommand.failExecute = true;

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> manager.execute(failingCommand)
        );

        assertSame(failingCommand.failure, exception);

        assertEquals("A", editor.getText());
        assertHistory(1, 1);

        // Previous redo history must still be available.
        manager.redo();

        assertEquals("AB", editor.getText());
        assertHistory(2, 0);
    }

    @Test
    void testFailedUndoPreservesBothStacks() {
        FailingCommand failingCommand = new FailingCommand(
                new InsertCommand(editor, "A")
        );

        manager.execute(failingCommand);
        manager.execute(new InsertCommand(editor, "B"));

        manager.undo();

        assertHistory(1, 1);

        failingCommand.failUndo = true;

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                manager::undo
        );

        assertSame(failingCommand.failure, exception);

        assertEquals("A", editor.getText());
        assertHistory(1, 1);

        // Retry after resolving the failure.
        failingCommand.failUndo = false;

        manager.undo();

        assertEquals("", editor.getText());
        assertHistory(0, 2);

        manager.redo();
        assertEquals("A", editor.getText());

        manager.redo();
        assertEquals("AB", editor.getText());

        assertHistory(2, 0);
    }

    @Test
    void testFailedRedoPreservesBothStacks() {
        manager.execute(new InsertCommand(editor, "A"));

        FailingCommand failingCommand = new FailingCommand(
                new InsertCommand(editor, "B")
        );

        manager.execute(failingCommand);
        manager.undo();

        assertHistory(1, 1);

        failingCommand.failRedo = true;

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                manager::redo
        );

        assertSame(failingCommand.failure, exception);

        assertEquals("A", editor.getText());
        assertHistory(1, 1);

        // Retry after resolving the failure.
        failingCommand.failRedo = false;

        manager.redo();

        assertEquals("AB", editor.getText());
        assertHistory(2, 0);
    }

    @Test
    void testUndoRestoresOriginalSelection() {
        manager.execute(
                new InsertCommand(editor, "HelloWorld")
        );

        editor.selectText(5, 10);
        editor.setCursorPosition(7);

        manager.execute(
                new ReplaceCommand(editor, 5, 10, "Java")
        );

        assertEquals("HelloJava", editor.getText());
        assertFalse(editor.hasSelection());
        assertHistory(2, 0);

        manager.undo();

        assertEquals("HelloWorld", editor.getText());
        assertTrue(editor.hasSelection());
        assertEquals(5, editor.getSelectionStart());
        assertEquals(10, editor.getSelectionEnd());
        assertEquals(7, editor.getCursorPosition());
        assertHistory(1, 1);

        manager.redo();

        assertEquals("HelloJava", editor.getText());
        assertFalse(editor.hasSelection());
        assertEquals(9, editor.getCursorPosition());
        assertHistory(2, 0);
    }

    // Helper method for checking both history stacks.
    private void assertHistory(int undoCount, int redoCount) {
        assertEquals(undoCount, manager.getUndoCount());
        assertEquals(redoCount, manager.getRedoCount());

        assertEquals(undoCount > 0, manager.canUndo());
        assertEquals(redoCount > 0, manager.canRedo());
    }

    // Custom command for simulating operation failures.
    private static final class FailingCommand
            implements Command {

        private final Command delegate;

        private final IllegalStateException failure =
                new IllegalStateException(
                        "Simulated command failure"
                );

        private boolean failExecute;
        private boolean failUndo;
        private boolean failRedo;

        private FailingCommand(Command delegate) {
            this.delegate = delegate;
        }

        @Override
        public void execute() {
            if (failExecute) {
                throw failure;
            }

            delegate.execute();
        }

        @Override
        public void undo() {
            if (failUndo) {
                throw failure;
            }

            delegate.undo();
        }

        @Override
        public void redo() {
            if (failRedo) {
                throw failure;
            }

            delegate.redo();
        }
    }
}
