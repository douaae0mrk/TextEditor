package com.texteditor.ui;

import com.texteditor.debug.RopeDebugNode;
import javafx.scene.control.TreeItem;
import org.junit.jupiter.api.Test;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class RopeTreeViewTest {
    @BeforeAll
    static void initializeJavaFX() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            // JavaFX is already initialized.
            Platform.runLater(latch::countDown);
        }

        assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX initialization timed out"
        );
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

    @Test
    void shouldCreateLeafItem() {
        RopeDebugNode node = leaf("Hello");

        TreeItem<RopeDebugNode> item =
                RopeTreeView.createTreeItem(node);

        assertTrue(item.isLeaf());
        assertEquals(node, item.getValue());
        assertTrue(item.getChildren().isEmpty());
    }

    @Test
    void shouldNotLoadChildrenBeforeExpansion() {
        RopeDebugNode node =
                branch(leaf("Hello"), leaf("World"));

        TreeItem<RopeDebugNode> item =
                RopeTreeView.createTreeItem(node);

        assertFalse(item.isLeaf());
        assertTrue(item.getChildren().isEmpty());
    }

    @Test
    void shouldLoadChildrenWhenExpanded() {
        RopeDebugNode node =
                branch(leaf("Hello"), leaf("World"));

        TreeItem<RopeDebugNode> item =
                RopeTreeView.createTreeItem(node);

        item.setExpanded(true);

        assertEquals(2, item.getChildren().size());

        assertEquals(node.left(),
                item.getChildren().get(0).getValue());

        assertEquals(node.right(),
                item.getChildren().get(1).getValue());
    }

    @Test
    void shouldNotLoadGrandchildrenImmediately() {
        RopeDebugNode left =
                branch(leaf("A"), leaf("B"));

        RopeDebugNode right =
                branch(leaf("C"), leaf("D"));

        TreeItem<RopeDebugNode> root =
                RopeTreeView.createTreeItem(branch(left, right));

        root.setExpanded(true);

        TreeItem<RopeDebugNode> leftItem =
                root.getChildren().get(0);

        assertTrue(leftItem.getChildren().isEmpty());

        leftItem.setExpanded(true);

        assertEquals(2, leftItem.getChildren().size());

        assertTrue(
                root.getChildren().get(1).getChildren().isEmpty()
        );
    }

    @Test
    void shouldNotDuplicateChildrenWhenReexpanded() {
        RopeDebugNode node =
                branch(leaf("Hello"), leaf("World"));

        TreeItem<RopeDebugNode> item =
                RopeTreeView.createTreeItem(node);

        item.setExpanded(true);
        TreeItem<RopeDebugNode> firstChild =
                item.getChildren().get(0);

        item.setExpanded(false);
        item.setExpanded(true);

        assertEquals(2, item.getChildren().size());
        assertSame(firstChild, item.getChildren().get(0));
    }

    @Test
    void shouldPreserveShortText() {
        assertEquals("Hello",
                RopeTreeView.previewText("Hello"));
    }

    @Test
    void shouldTruncateLongText() {
        String text = "a".repeat(512);

        assertEquals(
                "a".repeat(30) + "...",
                RopeTreeView.previewText(text)
        );
    }

    @Test
    void shouldEscapeNewlinesAndTabs() {
        assertEquals(
                "Hello\\nWorld\\t!",
                RopeTreeView.previewText("Hello\nWorld\t!")
        );
    }
}