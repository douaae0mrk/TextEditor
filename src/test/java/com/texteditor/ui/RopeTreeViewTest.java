package com.texteditor.ui;

import com.texteditor.debug.RopeDebugNode;
import javafx.application.Platform;
import javafx.scene.control.TreeItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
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

    private void runOnFxThread(Runnable action)
            throws Exception {

        FutureTask<Void> task =
                new FutureTask<>(action, null);

        Platform.runLater(task);

        task.get(10, TimeUnit.SECONDS);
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

    // Lazy loading tests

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

        assertEquals(
                node.left(),
                item.getChildren().get(0).getValue()
        );

        assertEquals(
                node.right(),
                item.getChildren().get(1).getValue()
        );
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

    // Text preview tests

    @Test
    void shouldPreserveShortText() {

        assertEquals(
                "Hello",
                RopeTreeView.previewText("Hello")
        );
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

    // Expansion preservation tests

    @Test
    void shouldPreserveExpandedBranchesAfterRefresh()
            throws Exception {

        runOnFxThread(() -> {

            RopeTreeView view = new RopeTreeView();

            RopeDebugNode before = branch(
                    branch(leaf("A"), leaf("B")),
                    branch(leaf("C"), leaf("D"))
            );

            view.setSnapshot(before);

            view.getRoot()
                    .getChildren()
                    .get(0)
                    .setExpanded(true);

            RopeDebugNode after = branch(
                    branch(leaf("AX"), leaf("B")),
                    branch(leaf("C"), leaf("D"))
            );

            view.setSnapshot(after);

            assertTrue(view.getRoot().isExpanded());

            assertTrue(
                    view.getRoot()
                            .getChildren()
                            .get(0)
                            .isExpanded()
            );

            assertFalse(
                    view.getRoot()
                            .getChildren()
                            .get(1)
                            .isExpanded()
            );

            assertEquals(
                    after,
                    view.getRoot().getValue()
            );

            assertEquals(
                    "AX",
                    view.getRoot()
                            .getChildren()
                            .get(0)
                            .getChildren()
                            .get(0)
                            .getValue()
                            .text()
            );
        });
    }

    @Test
    void shouldPreserveCollapsedRootAfterRefresh()
            throws Exception {

        runOnFxThread(() -> {

            RopeTreeView view = new RopeTreeView();

            view.setSnapshot(
                    branch(leaf("A"), leaf("B"))
            );

            view.getRoot().setExpanded(false);

            view.setSnapshot(
                    branch(leaf("AX"), leaf("B"))
            );

            assertFalse(view.getRoot().isExpanded());

            assertTrue(
                    view.getRoot().getChildren().isEmpty()
            );
        });
    }

    @Test
    void shouldHandleBranchBecomingLeaf()
            throws Exception {

        runOnFxThread(() -> {

            RopeTreeView view = new RopeTreeView();

            view.setSnapshot(
                    branch(leaf("Hello"), leaf("World"))
            );

            assertTrue(view.getRoot().isExpanded());

            view.setSnapshot(leaf("Hello"));

            assertTrue(view.getRoot().isLeaf());

            assertTrue(
                    view.getRoot().getChildren().isEmpty()
            );

            assertEquals(
                    "Hello",
                    view.getRoot().getValue().text()
            );
        });
    }

    @Test
    void shouldNotLoadCollapsedSubtreesDuringRefresh()
            throws Exception {

        runOnFxThread(() -> {

            RopeTreeView view = new RopeTreeView();

            view.setSnapshot(
                    branch(
                            branch(leaf("A"), leaf("B")),
                            branch(leaf("C"), leaf("D"))
                    )
            );

            view.setSnapshot(
                    branch(
                            branch(leaf("AX"), leaf("B")),
                            branch(leaf("C"), leaf("D"))
                    )
            );

            assertEquals(
                    2,
                    view.getRoot().getChildren().size()
            );

            for (TreeItem<RopeDebugNode> child
                    : view.getRoot().getChildren()) {

                assertFalse(child.isExpanded());

                assertTrue(child.getChildren().isEmpty());
            }
        });
    }

    @Test
    void shouldClearPreviouslyExpandedTree()
            throws Exception {

        runOnFxThread(() -> {

            RopeTreeView view = new RopeTreeView();

            view.setSnapshot(
                    branch(leaf("A"), leaf("B"))
            );

            view.setSnapshot(null);

            assertNull(view.getRoot());
        });
    }
}