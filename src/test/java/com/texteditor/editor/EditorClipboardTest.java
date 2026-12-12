
package com.texteditor.editor;

import com.texteditor.rope.Rope;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EditorClipboardTest {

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
    // Clipboard behavior tests
    // --------------------------------------------------

    @Test
    void testCopySelectedText() {
        editor.selectText(0, 5);

        controller.handleCopy();

        assertEquals("Hello", clipboard.readText().orElseThrow());
        assertEquals("Hello World", editor.getText());
        assertTrue(editor.hasSelection());
    }

    @Test
    void testCutWhenClipboardWriteFails() {
        editor.selectText(0, 5);

        clipboard.setWritable(false);

        controller.handleCut();

        assertEquals("Hello World", editor.getText());
        assertEquals(5, editor.getCursorPosition());
        assertTrue(editor.hasSelection());
        assertEquals(0, editor.getSelectionStart());
        assertEquals(5, editor.getSelectionEnd());
    }

    @Test
    void testPasteWithoutClipboardText() {
        editor.selectText(0, 5);

        controller.handlePaste();

        assertEquals("Hello World", editor.getText());
        assertTrue(editor.hasSelection());
    }

    @Test
    void testCopyWithoutSelectionPreservesClipboard() {
        clipboard.writeText("Previous content");

        controller.handleCopy();

        assertEquals(
                "Previous content",
                clipboard.readText().orElseThrow()
        );

        assertEquals("Hello World", editor.getText());
    }

    // --------------------------------------------------
    // Performance regression tests
    // --------------------------------------------------

    @Test
    void testCopyDoesNotConvertEntireRope() {
        Rope rope = new Rope("Hello World") {
            @Override
            public String toString() {
                throw new AssertionError(
                        "Full Rope conversion is unnecessary"
                );
            }
        };

        Editor localEditor = new Editor(rope);

        EditorController localController =
                new EditorController(localEditor, clipboard);

        localEditor.selectText(0, 5);

        localController.handleCopy();

        assertEquals(
                "Hello",
                clipboard.readText().orElseThrow()
        );
    }

    @Test
    void testCutDoesNotConvertEntireRope() {
        Rope rope = new Rope("Hello World") {
            @Override
            public String toString() {
                throw new AssertionError(
                        "Full Rope conversion is unnecessary"
                );
            }
        };

        Editor localEditor = new Editor(rope);

        EditorController localController =
                new EditorController(localEditor, clipboard);

        localEditor.selectText(0, 5);

        localController.handleCut();

        assertEquals(
                "Hello",
                clipboard.readText().orElseThrow()
        );

        assertEquals(" World", rope.substring(0, rope.length()));
        assertEquals(0, localEditor.getCursorPosition());
        assertFalse(localEditor.hasSelection());
    }
}
