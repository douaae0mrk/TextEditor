package com.texteditor.editor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SelectionTest {

    @Test
    void testDefaultConstructor() {
        Selection selection = new Selection();

        assertEquals(0, selection.getStart());
        assertEquals(0, selection.getEnd());
        assertTrue(selection.isEmpty());
    }

    @Test
    void testParameterizedConstructor() {
        Selection selection = new Selection(2, 7);

        assertEquals(2, selection.getStart());
        assertEquals(7, selection.getEnd());
    }

    @Test
    void testInvalidBoundaries() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Selection(-1, 5)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Selection(5, 2)
        );
    }

    @Test
    void testSetSelection() {
        Selection selection = new Selection();

        selection.setSelection(3, 8);

        assertEquals(3, selection.getStart());
        assertEquals(8, selection.getEnd());
    }

    @Test
    void testClearSelection() {
        Selection selection = new Selection(2, 7);

        selection.clear(4);

        assertEquals(4, selection.getStart());
        assertEquals(4, selection.getEnd());
        assertTrue(selection.isEmpty());
    }

    @Test
    void testGetLength() {
        Selection selection = new Selection(2, 7);

        assertEquals(5, selection.getLength());
    }

    @Test
    void testEmptySelection() {
        Selection selection = new Selection(4, 4);

        assertTrue(selection.isEmpty());
        assertEquals(0, selection.getLength());
    }
}