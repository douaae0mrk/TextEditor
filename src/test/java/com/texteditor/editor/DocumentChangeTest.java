
package com.texteditor.editor;

import com.texteditor.rope.Rope;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DocumentChangeTest {

    private Editor editor;
    private EditorController controller;
    private InMemoryClipboard clipboard;

    private int notificationCount;

    @BeforeEach
    void setUp() {
        editor = new Editor(new Rope("Hello World"));
        clipboard = new InMemoryClipboard();

        controller = new EditorController(editor, clipboard);

        notificationCount = 0;

        controller.addDocumentChangeListener(
                () -> notificationCount++
        );
    }

    @Test
    void testSuccessfulInsertionNotifiesListener() {
        controller.handleTextInput("!");

        assertEquals(1, notificationCount);
    }

    @Test
    void testSuccessfulDeletionNotifiesListener() {
        editor.setCursorPosition(5);

        controller.handleBackspace();

        assertEquals(1, notificationCount);
    }

    @Test
    void testSuccessfulCutNotifiesListener() {
        controller.handleSelection(0, 5);

        controller.handleCut();

        assertEquals(1, notificationCount);
    }

    @Test
    void testSuccessfulPasteNotifiesListener() {
        clipboard.writeText("ABC");

        controller.handlePaste();

        assertEquals(1, notificationCount);
    }

    @Test
    void testEachSuccessfulEditProducesOneNotification() {
        controller.handleTextInput("A");
        controller.handleTextInput("B");
        controller.handleTextInput("C");

        assertEquals(3, notificationCount);
    }

    @Test
    void testEmptyInsertionDoesNotNotifyListener() {
        controller.handleTextInput("");

        assertEquals(0, notificationCount);
    }

    @Test
    void testIdenticalReplacementDoesNotNotifyListener() {
        controller.handleSelection(0, 5);

        controller.handleTextInput("Hello");

        assertEquals(0, notificationCount);
    }

    @Test
    void testBoundaryOperationsDoNotNotifyListener() {
        controller.handleBackspace();

        editor.moveCursorToEnd();

        controller.handleDelete();

        assertEquals(0, notificationCount);
    }

    @Test
    void testNavigationAndSelectionDoNotNotifyListener() {
        controller.handleArrowRight();
        controller.handleArrowLeft();
        controller.handleEnd();
        controller.handleHome();
        controller.handleSelection(0, 5);
        controller.handleClearSelection();

        assertEquals(0, notificationCount);
    }

    @Test
    void testCopyDoesNotNotifyListener() {
        controller.handleSelection(0, 5);

        controller.handleCopy();

        assertEquals(0, notificationCount);
    }

    @Test
    void testFailedCutDoesNotNotifyListener() {
        controller.handleSelection(0, 5);

        clipboard.setWritable(false);

        controller.handleCut();

        assertEquals(0, notificationCount);
    }

    @Test
    void testFailedEditingOperationDoesNotNotifyListener() {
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

        failingController.addDocumentChangeListener(
                () -> notificationCount++
        );

        failingController.handleTextInput("!");

        assertEquals(0, notificationCount);
    }

    @Test
    void testMultipleListenersAreNotified() {
        int[] secondListenerCount = {0};

        controller.addDocumentChangeListener(
                () -> secondListenerCount[0]++
        );

        controller.handleTextInput("A");

        assertEquals(1, notificationCount);
        assertEquals(1, secondListenerCount[0]);
    }

    @Test
    void testRemovedListenerIsNotNotified() {
        int[] removedListenerCount = {0};

        DocumentChangeListener listener =
                () -> removedListenerCount[0]++;

        controller.addDocumentChangeListener(listener);
        controller.removeDocumentChangeListener(listener);

        controller.handleTextInput("A");

        assertEquals(0, removedListenerCount[0]);
        assertEquals(1, notificationCount);
    }
}
