package com.texteditor.ui;

import com.texteditor.debug.RopeDebugNode;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;

public class RopeTreeView extends TreeView<RopeDebugNode> {

    private static final int MAX_PREVIEW_LENGTH = 30;

    public RopeTreeView() {

        setShowRoot(true);

        setCellFactory(tree -> new TreeCell<RopeDebugNode>() {

            @Override
            protected void updateItem(RopeDebugNode node, boolean empty) {
                super.updateItem(node, empty);
                if (empty || node == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                setText(formatNode(node));
            }
        });
    }

    public void setSnapshot(RopeDebugNode snapshot) {
        if (snapshot == null) {
            setRoot(null);
            return;
        }
        TreeItem<RopeDebugNode> root =
                createTreeItem(snapshot);
        setRoot(root);
        root.setExpanded(true);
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

    private static class LazyTreeItem extends TreeItem<RopeDebugNode> {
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