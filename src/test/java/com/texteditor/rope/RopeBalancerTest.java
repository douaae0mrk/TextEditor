package com.texteditor.rope;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RopeBalancerTest {

    private RopeLeaf leaf(String text) {
        return new RopeLeaf(text);
    }

    private RopeLeaf fullLeaf(String character) {
        return leaf(character.repeat(RopeLeaf.MAX_LEAF_SIZE));
    }

    @Test
    void testNullAndEdgeCases() {

        assertNull(RopeBalancer.join(null, null));

        RopeLeaf node = leaf("hello");

        RopeNode joinedLeft = RopeBalancer.join(null, node);
        RopeNode joinedRight = RopeBalancer.join(node, null);

        assertEquals(node, joinedLeft);
        assertEquals(node, joinedRight);

        assertEquals(-1, RopeBalancer.height(null));
        assertTrue(RopeBalancer.isBalanced(null));
        assertTrue(RopeBalancer.isBalanced(node));

        assertValidMetadata(joinedLeft);
        assertValidMetadata(joinedRight);
    }

    @Test
    void testBuildBalancedAndIsBalanced() {

        List<RopeLeaf> leaves = Arrays.asList(
                leaf("a"), leaf("b"), leaf("c"), leaf("d"),
                leaf("e"), leaf("f"), leaf("g")
        );

        RopeNode root = RopeBalancer.buildBalanced(leaves);

        assertNotNull(root);

        assertTrue(
                RopeBalancer.isBalanced(root),
                "Built tree should satisfy AVL balance"
        );

        assertEquals(7, root.length());
        assertEquals("abcdefg", root.toString());

        assertValidMetadata(root);
    }

    @Test
    void testJoinMergesCompatibleLeaves() {

        RopeNode left = leaf("left");
        RopeNode right = leaf("right");

        RopeNode joined = RopeBalancer.join(left, right);

        assertTrue(joined.isLeaf());
        assertTrue(RopeBalancer.isBalanced(joined));

        assertEquals(0, RopeBalancer.height(joined));
        assertEquals(9, joined.length());
        assertEquals("leftright", joined.toString());

        assertValidMetadata(joined);
    }

    @Test
    void testJoinCompatibleHeights() {

        RopeNode left = fullLeaf("A");
        RopeNode right = fullLeaf("B");

        RopeNode joined = RopeBalancer.join(left, right);

        assertFalse(joined.isLeaf());
        assertTrue(RopeBalancer.isBalanced(joined));

        assertEquals(1, RopeBalancer.height(joined));

        assertEquals(
                2 * RopeLeaf.MAX_LEAF_SIZE,
                joined.length()
        );

        assertEquals(
                left.toString() + right.toString(),
                joined.toString()
        );

        assertValidMetadata(joined);
    }

    @Test
    void testJoinSignificantlyDifferentHeightsLeftTaller() {

        List<RopeLeaf> leftLeaves = Arrays.asList(
                fullLeaf("1"),
                fullLeaf("2"),
                fullLeaf("3"),
                fullLeaf("4")
        );

        RopeNode leftTree =
                RopeBalancer.buildBalanced(leftLeaves);

        RopeNode rightTree = fullLeaf("5");

        assertEquals(2, leftTree.height());
        assertEquals(0, rightTree.height());

        assertValidMetadata(leftTree);
        assertValidMetadata(rightTree);

        String expected =
                leftTree.toString() + rightTree.toString();

        RopeNode joined =
                RopeBalancer.join(leftTree, rightTree);

        assertTrue(RopeBalancer.isBalanced(joined));

        assertEquals(3, joined.height());

        assertEquals(
                5 * RopeLeaf.MAX_LEAF_SIZE,
                joined.length()
        );

        assertEquals(expected, joined.toString());

        assertValidMetadata(joined);
    }

    @Test
    void testJoinSignificantlyDifferentHeightsRightTaller() {

        RopeNode leftTree = fullLeaf("1");

        List<RopeLeaf> rightLeaves = Arrays.asList(
                fullLeaf("2"),
                fullLeaf("3"),
                fullLeaf("4"),
                fullLeaf("5")
        );

        RopeNode rightTree =
                RopeBalancer.buildBalanced(rightLeaves);

        assertEquals(0, leftTree.height());
        assertEquals(2, rightTree.height());

        assertValidMetadata(leftTree);
        assertValidMetadata(rightTree);

        String expected =
                leftTree.toString() + rightTree.toString();

        RopeNode joined =
                RopeBalancer.join(leftTree, rightTree);

        assertTrue(RopeBalancer.isBalanced(joined));

        assertEquals(3, joined.height());

        assertEquals(
                5 * RopeLeaf.MAX_LEAF_SIZE,
                joined.length()
        );

        assertEquals(expected, joined.toString());

        assertValidMetadata(joined);
    }

    @Test
    void testBalanceUnbalancedTree() {

        RopeNode root = new RopeBranch(
                new RopeBranch(
                        new RopeBranch(
                                fullLeaf("A"),
                                fullLeaf("B")
                        ),
                        fullLeaf("C")
                ),
                fullLeaf("D")
        );

        assertFalse(RopeBalancer.isBalanced(root));
        assertEquals(3, root.height());

        String expected = root.toString();

        RopeNode balanced = RopeBalancer.balance(root);

        assertTrue(RopeBalancer.isBalanced(balanced));

        assertEquals(2, balanced.height());

        assertEquals(
                4 * RopeLeaf.MAX_LEAF_SIZE,
                balanced.length()
        );

        assertEquals(expected, balanced.toString());

        assertValidMetadata(balanced);
    }

    @Test
    void testJoinTriggersLeftRotation() {

        RopeNode left = new RopeBranch(
                fullLeaf("A"),
                new RopeBranch(
                        fullLeaf("B"),
                        fullLeaf("C")
                )
        );

        RopeNode right = fullLeaf("D");

        assertTrue(RopeBalancer.isBalanced(left));

        assertValidMetadata(left);
        assertValidMetadata(right);

        String expected =
                left.toString() + right.toString();

        RopeNode joined = RopeBalancer.join(left, right);

        assertTrue(RopeBalancer.isBalanced(joined));
        assertEquals(2, joined.height());

        assertEquals(
                4 * RopeLeaf.MAX_LEAF_SIZE,
                joined.length()
        );

        assertEquals(expected, joined.toString());

        assertValidMetadata(joined);
    }

    @Test
    void testJoinTriggersRightRotation() {

        RopeNode left = fullLeaf("A");

        RopeNode right = new RopeBranch(
                new RopeBranch(
                        fullLeaf("B"),
                        fullLeaf("C")
                ),
                fullLeaf("D")
        );

        assertTrue(RopeBalancer.isBalanced(right));

        assertValidMetadata(left);
        assertValidMetadata(right);

        String expected =
                left.toString() + right.toString();

        RopeNode joined = RopeBalancer.join(left, right);

        assertTrue(RopeBalancer.isBalanced(joined));
        assertEquals(2, joined.height());

        assertEquals(
                4 * RopeLeaf.MAX_LEAF_SIZE,
                joined.length()
        );

        assertEquals(expected, joined.toString());

        assertValidMetadata(joined);
    }

    @Test
    void testJoinMergesAtMaximumLeafSize() {

        int half = RopeLeaf.MAX_LEAF_SIZE / 2;

        String leftText = "a".repeat(half);

        String rightText = "b".repeat(
                RopeLeaf.MAX_LEAF_SIZE - half
        );

        RopeNode joined = RopeBalancer.join(
                leaf(leftText),
                leaf(rightText)
        );

        assertTrue(joined.isLeaf());
        assertEquals(0, joined.height());

        assertEquals(
                RopeLeaf.MAX_LEAF_SIZE,
                joined.length()
        );

        assertEquals(
                leftText + rightText,
                joined.toString()
        );

        assertValidMetadata(joined);
    }

    @Test
    void testJoinDoesNotMergeAboveMaximumLeafSize() {

        RopeNode joined = RopeBalancer.join(
                fullLeaf("A"),
                leaf("B")
        );

        assertFalse(joined.isLeaf());
        assertEquals(1, joined.height());

        assertEquals(
                RopeLeaf.MAX_LEAF_SIZE + 1,
                joined.length()
        );

        assertEquals(
                "A".repeat(RopeLeaf.MAX_LEAF_SIZE) + "B",
                joined.toString()
        );

        assertValidMetadata(joined);
    }

    private void assertValidMetadata(RopeNode node) {

        assertNotNull(node);

        if (node.isLeaf()) {

            RopeLeaf leaf = (RopeLeaf) node;

            assertEquals(
                    0,
                    leaf.height(),
                    "Leaf height must be zero"
            );

            assertEquals(
                    leaf.getText().length(),
                    leaf.length(),
                    "Leaf length must match its text length"
            );

            assertTrue(
                    leaf.length() <= RopeLeaf.MAX_LEAF_SIZE,
                    "Leaf exceeds maximum capacity"
            );

            return;
        }

        RopeBranch branch = (RopeBranch) node;

        RopeNode left = branch.getLeft();
        RopeNode right = branch.getRight();

        assertValidMetadata(left);
        assertValidMetadata(right);

        assertEquals(
                left.length(),
                branch.getWeight(),
                "Incorrect cached weight"
        );

        assertEquals(
                left.length() + right.length(),
                branch.length(),
                "Incorrect cached length"
        );

        assertEquals(
                Math.max(left.height(), right.height()) + 1,
                branch.height(),
                "Incorrect cached height"
        );

        assertTrue(
                Math.abs(left.height() - right.height()) <= 1,
                "AVL balance condition violated"
        );
    }
}