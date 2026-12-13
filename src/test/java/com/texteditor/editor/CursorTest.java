package com.texteditor.editor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CursorTest {

    @Test
    void testDefaultConstructor() {
        Cursor cursor = new Cursor();

        assertEquals(0, cursor.getPosition());
    }

    @Test
    void testParameterizedConstructor() {
        Cursor cursor = new Cursor(5);

        assertEquals(5, cursor.getPosition());
    }

    @Test
    void testNegativePositionThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Cursor(-1)
        );
    }

    @Test
    void testSetPosition() {
        Cursor cursor = new Cursor();

        cursor.setPosition(5);

        assertEquals(5, cursor.getPosition());
    }

    @Test
    void testMoveLeft() {
        Cursor cursor = new Cursor(5);

        cursor.moveLeft();

        assertEquals(4, cursor.getPosition());
    }

    @Test
    void testMoveLeftAtStart() {
        Cursor cursor = new Cursor();

        cursor.moveLeft();

        assertEquals(0, cursor.getPosition());
    }

    @Test
    void testMoveRight() {
        Cursor cursor = new Cursor(5);

        cursor.moveRight();

        assertEquals(6, cursor.getPosition());
    }

    @Test
    void testMoveToStart() {
        Cursor cursor = new Cursor(5);

        cursor.moveToStart();

        assertEquals(0, cursor.getPosition());
    }

    @Test
    void testMoveToEnd() {
        Cursor cursor = new Cursor(2);

        cursor.moveToEnd(10);

        assertEquals(10, cursor.getPosition());
    }
}