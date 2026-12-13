package com.texteditor.ui;

import com.texteditor.rope.Rope;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class RopeDebugPanelTest {

    @BeforeAll
    static void initializeJavaFX() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            Platform.runLater(latch::countDown);
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
    }

    private void runOnFxThread(Runnable action)
            throws Exception {

        FutureTask<Void> task =
                new FutureTask<>(action, null);

        Platform.runLater(task);

        task.get(10, TimeUnit.SECONDS);
    }

    @Test
    void shouldDisplayInitialStatistics() throws Exception {

        runOnFxThread(() -> {

            Rope rope = new Rope("Hello");

            RopeDebugPanel panel = new RopeDebugPanel();

            panel.setRope(rope);

            assertEquals(5, panel.getStatistics().length());
            assertEquals(1, panel.getStatistics().leafCount());

            assertNotNull(panel.getTreeView().getRoot());
        });
    }

    @Test
    void shouldRefreshAfterModification() throws Exception {

        runOnFxThread(() -> {

            Rope rope = new Rope("Hello");

            RopeDebugPanel panel = new RopeDebugPanel();

            panel.setRope(rope);

            rope.insert(5, " World");

            panel.refreshNow();

            assertEquals(11, panel.getStatistics().length());

            assertEquals(
                    11,
                    panel.getTreeView()
                            .getRoot()
                            .getValue()
                            .length()
            );
        });
    }

    @Test
    void shouldNotRefreshWhenHidden() throws Exception {

        runOnFxThread(() -> {

            Rope rope = new Rope("Hello");

            RopeDebugPanel panel = new RopeDebugPanel();

            panel.setRope(rope);
            panel.setVisible(false);

            rope.insert(5, " World");

            panel.requestRefresh();
            panel.refreshNow();

            assertEquals(5, panel.getStatistics().length());
            assertFalse(panel.isRefreshPending());
        });
    }

    @Test
    void shouldRefreshWhenReopened() throws Exception {

        runOnFxThread(() -> {

            Rope rope = new Rope("Hello");

            RopeDebugPanel panel = new RopeDebugPanel();

            panel.setRope(rope);
            panel.setVisible(false);

            rope.insert(5, " World");

            panel.setVisible(true);

            assertEquals(11, panel.getStatistics().length());
        });
    }

    @Test
    void shouldCancelPendingRefreshWhenHidden()
            throws Exception {

        runOnFxThread(() -> {

            RopeDebugPanel panel = new RopeDebugPanel();

            panel.setRope(new Rope("Hello"));

            panel.requestRefresh();

            assertTrue(panel.isRefreshPending());

            panel.setVisible(false);

            assertFalse(panel.isRefreshPending());
        });
    }

    @Test
    void shouldClearTreeForEmptyRope() throws Exception {

        runOnFxThread(() -> {

            RopeDebugPanel panel = new RopeDebugPanel();

            panel.setRope(new Rope());

            assertEquals(0, panel.getStatistics().length());
            assertEquals(0, panel.getStatistics().totalNodes());

            assertNull(panel.getTreeView().getRoot());
        });
    }
}