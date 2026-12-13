package com.texteditor.debug;

import com.texteditor.rope.Rope;
import com.texteditor.rope.RopeLeaf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RopeStatisticsTest {

    @Test
    void shouldCalculateEmptyRopeStatistics() {

        RopeStatistics stats = RopeStatistics.from(null);

        assertEquals(0, stats.length());
        assertEquals(-1, stats.height());
        assertEquals(0, stats.leafCount());
        assertEquals(0, stats.branchCount());
        assertEquals(0, stats.totalNodes());
        assertTrue(stats.balanced());
    }

    @Test
    void shouldCalculateSingleLeafStatistics() {

        Rope rope = new Rope("Hello");

        RopeStatistics stats = RopeStatistics.from(
                RopeTreeSnapshot.capture(rope)
        );

        assertEquals(5, stats.length());
        assertEquals(0, stats.height());
        assertEquals(1, stats.leafCount());
        assertEquals(0, stats.branchCount());
        assertEquals(1, stats.totalNodes());
        assertTrue(stats.balanced());
    }

    @Test
    void shouldCalculateMultipleLeavesStatistics() {

        int size = RopeLeaf.MAX_LEAF_SIZE;

        Rope rope = new Rope("a".repeat(4 * size));

        RopeStatistics stats = RopeStatistics.from(
                RopeTreeSnapshot.capture(rope)
        );

        assertEquals(4 * size, stats.length());
        assertEquals(2, stats.height());
        assertEquals(4, stats.leafCount());
        assertEquals(3, stats.branchCount());
        assertEquals(7, stats.totalNodes());
        assertTrue(stats.balanced());
    }

    @Test
    void shouldUpdateStatisticsAfterDeletion() {

        Rope rope = new Rope("Hello World");

        RopeStatistics before = RopeStatistics.from(
                RopeTreeSnapshot.capture(rope)
        );

        rope.delete(5, 11);

        RopeStatistics after = RopeStatistics.from(
                RopeTreeSnapshot.capture(rope)
        );

        assertEquals(11, before.length());
        assertEquals(5, after.length());
        assertEquals(1, after.leafCount());
        assertEquals(0, after.branchCount());
    }

    @Test
    void shouldDetectUnbalancedTree() {

        RopeDebugNode a = leaf("A");
        RopeDebugNode b = leaf("B");
        RopeDebugNode c = leaf("C");
        RopeDebugNode d = leaf("D");

        RopeDebugNode root =
                branch(branch(branch(a, b), c), d);

        RopeStatistics stats = RopeStatistics.from(root);

        assertEquals(3, stats.height());
        assertEquals(4, stats.leafCount());
        assertEquals(3, stats.branchCount());
        assertFalse(stats.balanced());
    }

    private RopeDebugNode leaf(String text) {

        return new RopeDebugNode(
                RopeDebugNode.NodeType.LEAF,
                text.length(),
                0,
                null,
                text,
                null,
                null
        );
    }

    private RopeDebugNode branch(
            RopeDebugNode left,
            RopeDebugNode right) {

        return new RopeDebugNode(
                RopeDebugNode.NodeType.BRANCH,
                left.length() + right.length(),
                Math.max(left.height(), right.height()) + 1,
                left.length(),
                null,
                left,
                right
        );
    }
}