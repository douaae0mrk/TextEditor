package com.texteditor.debug;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RopeDebugNodeTest {

    @Test
    void shouldRepresentLeafNode() {

        RopeDebugNode leaf = new RopeDebugNode(
                RopeDebugNode.NodeType.LEAF,
                5,
                0,
                null,
                "Hello",
                null,
                null
        );

        assertTrue(leaf.isLeaf());
        assertEquals(5, leaf.length());
        assertEquals(0, leaf.height());
        assertEquals("Hello", leaf.text());

        assertNull(leaf.weight());
        assertNull(leaf.left());
        assertNull(leaf.right());
    }
}