package com.texteditor.ui;

import com.texteditor.debug.RopeDebugNode;
import com.texteditor.debug.RopeStatistics;
import com.texteditor.debug.RopeTreeSnapshot;
import com.texteditor.rope.Rope;

import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class RopeDebugPanel extends VBox {

    private static final int REFRESH_DELAY_MS = 250;

    private Rope rope;

    private final RopeTreeView treeView =
            new RopeTreeView();

    private final Label lengthLabel = new Label();
    private final Label heightLabel = new Label();
    private final Label leavesLabel = new Label();
    private final Label branchesLabel = new Label();
    private final Label totalNodesLabel = new Label();
    private final Label balanceLabel = new Label();

    private RopeStatistics statistics =
            RopeStatistics.from(null);

    private final PauseTransition refreshDelay =
            new PauseTransition(
                    Duration.millis(REFRESH_DELAY_MS)
            );

    public RopeDebugPanel() {

        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Rope Debug Panel");

        GridPane statisticsGrid = createStatisticsGrid();

        getChildren().addAll(
                title,
                statisticsGrid,
                treeView
        );

        VBox.setVgrow(treeView, Priority.ALWAYS);

        refreshDelay.setOnFinished(event -> refreshNow());

        visibleProperty().addListener(
                (observable, wasVisible, isVisible) -> {

                    if (isVisible) {
                        refreshNow();
                    } else {
                        refreshDelay.stop();
                    }
                }
        );

        updateStatisticsLabels();
    }

    private GridPane createStatisticsGrid() {

        GridPane grid = new GridPane();

        grid.setHgap(15);
        grid.setVgap(8);

        grid.addRow(0, new Label("Length:"), lengthLabel);
        grid.addRow(1, new Label("Height:"), heightLabel);
        grid.addRow(2, new Label("Leaves:"), leavesLabel);
        grid.addRow(3, new Label("Branches:"), branchesLabel);
        grid.addRow(4, new Label("Total nodes:"), totalNodesLabel);
        grid.addRow(5, new Label("AVL balanced:"), balanceLabel);

        return grid;
    }

    public void setRope(Rope rope) {

        refreshDelay.stop();

        this.rope = rope;

        refreshNow();
    }

    public void requestRefresh() {

        if (!isVisible() || rope == null) {
            return;
        }

        refreshDelay.playFromStart();
    }

    public void refreshNow() {

        refreshDelay.stop();

        if (!isVisible()) {
            return;
        }

        RopeDebugNode snapshot = rope == null
                ? null
                : RopeTreeSnapshot.capture(rope);

        statistics = RopeStatistics.from(snapshot);

        updateStatisticsLabels();

        treeView.setSnapshot(snapshot);
    }

    private void updateStatisticsLabels() {

        lengthLabel.setText(
                String.valueOf(statistics.length())
        );

        heightLabel.setText(
                String.valueOf(statistics.height())
        );

        leavesLabel.setText(
                String.valueOf(statistics.leafCount())
        );

        branchesLabel.setText(
                String.valueOf(statistics.branchCount())
        );

        totalNodesLabel.setText(
                String.valueOf(statistics.totalNodes())
        );

        balanceLabel.setText(
                statistics.balanced() ? "Yes" : "No"
        );
    }

    public RopeStatistics getStatistics() {
        return statistics;
    }

    public RopeTreeView getTreeView() {
        return treeView;
    }

    boolean isRefreshPending() {

        return refreshDelay.getStatus()
                == Animation.Status.RUNNING;
    }
}