package com.texteditor.debug;

import com.texteditor.rope.Rope;
import com.texteditor.rope.RopeLeaf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RopeTreeSnapshotTest {

    @Test
    void shouldCaptureEmptyRope() {
        Rope rope = new Rope();

        RopeDebugNode snapshot = RopeTreeSnapshot.capture(rope);

        assertNull(snapshot);
    }

    @Test
    void shouldCaptureSingleLeaf() {
        Rope rope = new Rope("Hello");

        RopeDebugNode snapshot = RopeTreeSnapshot.capture(rope);

        assertTrue(snapshot.isLeaf());
        assertEquals("Hello", snapshot.text());
        assertEquals(5, snapshot.length());
        assertEquals(0, snapshot.height());

        assertNull(snapshot.weight());
        assertNull(snapshot.left());
        assertNull(snapshot.right());
    }

    @Test
    void shouldCaptureBranchWithChildren() {
        String text = "a".repeat(RopeLeaf.MAX_LEAF_SIZE) + "Hello";
        Rope rope = new Rope(text);

        RopeDebugNode snapshot = RopeTreeSnapshot.capture(rope);

        assertEquals(RopeDebugNode.NodeType.BRANCH, snapshot.type());
        assertEquals(517, snapshot.length());
        assertEquals(512, snapshot.weight());
        assertEquals(1, snapshot.height());

        assertNull(snapshot.text());

        assertTrue(snapshot.left().isLeaf());
        assertTrue(snapshot.right().isLeaf());

        assertEquals("a".repeat(512), snapshot.left().text());
        assertEquals("Hello", snapshot.right().text());
    }

    @Test
    void shouldPreserveSnapshotAfterRopeModification() {
        Rope rope = new Rope("Hello");

        RopeDebugNode before = RopeTreeSnapshot.capture(rope);

        rope.insert(5, " World");

        RopeDebugNode after = RopeTreeSnapshot.capture(rope);

        assertEquals(5, before.length());
        assertEquals("Hello", before.text());

        assertEquals(11, after.length());
        assertNotEquals(before, after);
    }
}