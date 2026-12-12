
package com.texteditor.editor;

import com.texteditor.rope.Rope;

import javafx.application.Platform;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class EditorControllerTest {

    private Editor editor;
    private EditorController controller;

    // Initialize JavaFX before running the tests.
    @BeforeAll
    static void initializeJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
            assertTrue(latch.await(10, TimeUnit.SECONDS));
        } catch (IllegalStateException e) {
            // JavaFX toolkit is already initialized.
        }
    }

    // Execute JavaFX operations on the JavaFX Application Thread.
    private static <T> T runOnFXThread(Callable<T> action) {
        if (Platform.isFxApplicationThread()) {
            try {
                return action.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);

        try {
            return task.get(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @BeforeEach
    void setUp() {
        runOnFXThread(() -> {
            editor = new Editor(new Rope("Hello World"));
            controller = new EditorController(editor);
            return null;
        });
    }

    // --------------------------------------------------
    // Text input tests
    // --------------------------------------------------

    @Test
    void testHandleTextInput() {
        runOnFXThread(() -> {
            controller.handleTextInput("Hello");

            assertEquals("HelloHello World", editor.getText());
            assertEquals(5, editor.getCursorPosition());
            return null;
        });
    }

    @Test
    void testHandleTextInputReplacesSelection() {
        runOnFXThread(() -> {
            controller.handleSelection(0, 5);

            controller.handleTextInput("Goodbye");

            assertEquals("Goodbye World", editor.getText());
            assertEquals(7, editor.getCursorPosition());
            assertFalse(editor.hasSelection());
            return null;
        });
    }

    // --------------------------------------------------
    // Backspace tests
    // --------------------------------------------------

    @Test
    void testHandleBackspace() {
        runOnFXThread(() -> {
            editor.setCursorPosition(3);

            controller.handleBackspace();

            assertEquals("Helo World", editor.getText());
            assertEquals(2, editor.getCursorPosition());
            return null;
        });
    }

    @Test
    void testHandleBackspaceWithSelection() {
        runOnFXThread(() -> {
            controller.handleSelection(0, 5);

            controller.handleBackspace();

            assertEquals(" World", editor.getText());
            assertEquals(0, editor.getCursorPosition());
            assertFalse(editor.hasSelection());
            return null;

        });
    }

    @Test
    void testHandleBackspaceAtStart() {
        runOnFXThread(() -> {
            editor.setCursorPosition(0);

            controller.handleBackspace();

            assertEquals("Hello World", editor.getText());
            assertEquals(0, editor.getCursorPosition());
            return null;
        });
    }

    // --------------------------------------------------
    // Delete tests
    // --------------------------------------------------

    @Test
    void testHandleDelete() {
        runOnFXThread(() -> {
            editor.setCursorPosition(2);

            controller.handleDelete();

            assertEquals("Helo World", editor.getText());
            assertEquals(2, editor.getCursorPosition());
            return null;
        });
    }

    @Test
    void testHandleDeleteWithSelection() {
        runOnFXThread(() -> {
            controller.handleSelection(0, 5);

            controller.handleDelete();

            assertEquals(" World", editor.getText());
            assertEquals(0, editor.getCursorPosition());
            assertFalse(editor.hasSelection());
            return null;
        });
    }

    @Test
    void testHandleDeleteAtEnd() {
        runOnFXThread(() -> {
            editor.moveCursorToEnd();

            controller.handleDelete();

            assertEquals("Hello World", editor.getText());
            assertEquals(11, editor.getCursorPosition());
            return null;
        });
    }

    // --------------------------------------------------
    // Navigation tests
    // --------------------------------------------------

    @Test
    void testHandleArrowLeft() {
        runOnFXThread(() -> {
            editor.setCursorPosition(5);

            controller.handleArrowLeft();

            assertEquals(4, editor.getCursorPosition());
            return null;
        });
    }

    @Test
    void testHandleArrowLeftAtStart() {
        runOnFXThread(() -> {
            controller.handleArrowLeft();

            assertEquals(0, editor.getCursorPosition());
            return null;
        });
    }

    @Test
    void testHandleArrowRight() {
        runOnFXThread(() -> {
            controller.handleArrowRight();

            assertEquals(1, editor.getCursorPosition());
            return null;
        });
    }

    @Test
    void testHandleArrowRightAtEnd() {
        runOnFXThread(() -> {
            editor.moveCursorToEnd();

            controller.handleArrowRight();

            assertEquals(11, editor.getCursorPosition());
            return null;
        });
    }

    @Test
    void testHandleHome() {
        runOnFXThread(() -> {
            editor.setCursorPosition(7);

            controller.handleHome();

            assertEquals(0, editor.getCursorPosition());
            return null;
        });
    }

    @Test
    void testHandleEnd() {
        runOnFXThread(() -> {
            editor.setCursorPosition(2);

            controller.handleEnd();

            assertEquals(11, editor.getCursorPosition());
            return null;
        });
    }

    // --------------------------------------------------
    // Selection tests
    // --------------------------------------------------

    @Test
    void testHandleSelection() {
        runOnFXThread(() -> {
            controller.handleSelection(2, 7);

            assertTrue(editor.hasSelection());
            assertEquals(2, editor.getSelectionStart());
            assertEquals(7, editor.getSelectionEnd());
            return null;
        });
    }

    @Test
    void testHandleInvalidSelection() {
        runOnFXThread(() -> {
            editor.selectText(0, 5);

            assertDoesNotThrow(
                    () -> controller.handleSelection(2, 15)
            );

            assertEquals("Hello World", editor.getText());
            assertEquals(5, editor.getCursorPosition());

            assertTrue(editor.hasSelection());
            assertEquals(0, editor.getSelectionStart());
            assertEquals(5, editor.getSelectionEnd());

            return null;
        });
    }


    @Test
    void testHandleSelectAll() {
        runOnFXThread(() -> {
            controller.handleSelectAll();

            assertTrue(editor.hasSelection());
            assertEquals(0, editor.getSelectionStart());
            assertEquals(11, editor.getSelectionEnd());
            return null;
        });
    }

    @Test
    void testHandleClearSelection() {
        runOnFXThread(() -> {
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
            return null;
        });
    }

    // --------------------------------------------------
    // Copy tests
    // --------------------------------------------------

    @Test
    void testHandleCopy() {
        runOnFXThread(() -> {
            controller.handleSelection(0, 5);

            controller.handleCopy();

            Clipboard clipboard = Clipboard.getSystemClipboard();

            assertTrue(clipboard.hasString());
            assertEquals("Hello", clipboard.getString());
            assertEquals("Hello World", editor.getText());

            return null;
        });
    }

    @Test
    void testHandleCopyWithoutSelection() {
        runOnFXThread(() -> {
            controller.handleCopy();

            // Copy should not modify the document.
            assertEquals("Hello World", editor.getText());
            return null;
        });
    }

    // --------------------------------------------------
    // Cut tests
    // --------------------------------------------------

    @Test
    void testHandleCut() {
        runOnFXThread(() -> {
            controller.handleSelection(0, 5);

            controller.handleCut();

            Clipboard clipboard = Clipboard.getSystemClipboard();

            assertEquals("Hello", clipboard.getString());
            assertEquals(" World", editor.getText());
            assertEquals(0, editor.getCursorPosition());
            assertFalse(editor.hasSelection());

            return null;
        });
    }

    @Test
    void testHandleCutWithoutSelection() {
        runOnFXThread(() -> {
            controller.handleCut();

            assertEquals("Hello World", editor.getText());
            return null;
        });
    }

    // --------------------------------------------------
    // Paste tests
    // --------------------------------------------------

    @Test
    void testHandlePaste() {
        runOnFXThread(() -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();

            ClipboardContent content = new ClipboardContent();
            content.putString("Goodbye");
            clipboard.setContent(content);

            editor.setCursorPosition(5);

            controller.handlePaste();

            assertEquals("HelloGoodbye World", editor.getText());
            assertEquals(12, editor.getCursorPosition());

            return null;
        });
    }

    @Test
    void testHandlePasteReplacesSelection() {
        runOnFXThread(() -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();

            ClipboardContent content = new ClipboardContent();
            content.putString("Goodbye");
            clipboard.setContent(content);

            controller.handleSelection(0, 5);

            controller.handlePaste();

            assertEquals("Goodbye World", editor.getText());
            assertEquals(7, editor.getCursorPosition());
            assertFalse(editor.hasSelection());

            return null;
        });
    }

    @Test
    void testHandlePasteWithoutString() {
        runOnFXThread(() -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            clipboard.clear();

            String originalText = editor.getText();

            controller.handlePaste();

            assertEquals(originalText, editor.getText());
            return null;
        });
    }


    @Test
    void testHandleTextInputWhenRopeThrowsException() {
        runOnFXThread(() -> {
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
                    new EditorController(failingEditor);

            assertDoesNotThrow(
                    () -> failingController.handleTextInput("!")
            );

            assertEquals("Hello World", failingEditor.getText());
            assertEquals(0, failingEditor.getCursorPosition());
            assertFalse(failingEditor.hasSelection());

            return null;
        });
    }

}
