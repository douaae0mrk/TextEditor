package com.texteditor.ui;

import com.texteditor.debug.RopeDebugNode;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;

public class RopeTreeView extends TreeView<RopeDebugNode> {

    private static final int MAX_PREVIEW_LENGTH = 30;

    public RopeTreeView() {

        setShowRoot(true);

        setCellFactory(tree -> new TreeCell<RopeDebugNode>() {

            private final Tooltip details = new Tooltip();

            @Override
            protected void updateItem(
                    RopeDebugNode node, boolean empty) {

                super.updateItem(node, empty);

                if (empty || node == null) {
                    setText(null);
                    setGraphic(null);
                    setTooltip(null);
                    return;
                }

                String description = formatNode(node);
                setText(description);
                details.setText(description);
                setTooltip(details);
            }
        });
    }

    public void setSnapshot(RopeDebugNode snapshot) {

        if (snapshot == null) {
            setRoot(null);
            return;
        }

        TreeItem<RopeDebugNode> oldRoot = getRoot();

        TreeItem<RopeDebugNode> newRoot =
                createTreeItem(snapshot);

        if (oldRoot == null || oldRoot.isLeaf()) {

            if (!newRoot.isLeaf()) {
                newRoot.setExpanded(true);
            }

        } else {
            restoreExpansion(oldRoot, newRoot);
        }

        setRoot(newRoot);
    }

    private void restoreExpansion(
            TreeItem<RopeDebugNode> oldItem,
            TreeItem<RopeDebugNode> newItem) {

        if (oldItem.isLeaf() || newItem.isLeaf()) {
            return;
        }

        if (!oldItem.isExpanded()) {
            return;
        }

        newItem.setExpanded(true);

        int childCount = Math.min(
                oldItem.getChildren().size(),
                newItem.getChildren().size()
        );

        for (int i = 0; i < childCount; i++) {

            restoreExpansion(
                    oldItem.getChildren().get(i),
                    newItem.getChildren().get(i)
            );
        }
    }

    static TreeItem<RopeDebugNode> createTreeItem(
            RopeDebugNode node) {

        return new LazyTreeItem(node);
    }

    static String previewText(String text) {

        String preview = text
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");

        if (preview.length() > MAX_PREVIEW_LENGTH) {
            return preview.substring(0, MAX_PREVIEW_LENGTH)
                    + "...";
        }

        return preview;
    }

    private static String formatNode(RopeDebugNode node) {

        if (node.isLeaf()) {
            return "LEAF | L: " + node.length()
                    + " | H: " + node.height()
                    + " | \"" + previewText(node.text()) + "\"";
        }

        return "BRANCH | L: " + node.length()
                + " | H: " + node.height()
                + " | W: " + node.weight();
    }

    private static class LazyTreeItem
            extends TreeItem<RopeDebugNode> {

        private boolean childrenLoaded = false;

        LazyTreeItem(RopeDebugNode node) {

            super(node);

            expandedProperty().addListener(
                    (observable, wasExpanded, isExpanded) -> {

                        if (isExpanded) {
                            loadChildren();
                        }
                    }
            );
        }

        @Override
        public boolean isLeaf() {
            return getValue().isLeaf();
        }

        private void loadChildren() {

            if (childrenLoaded || isLeaf()) {
                return;
            }

            RopeDebugNode node = getValue();

            getChildren().addAll(
                    createTreeItem(node.left()),
                    createTreeItem(node.right())
            );

            childrenLoaded = true;
        }
    }
}