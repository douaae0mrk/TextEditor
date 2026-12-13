package com.texteditor.debug;

import com.texteditor.rope.*;

public final class RopeTreeSnapshot {

    private RopeTreeSnapshot() {
    }

    public static RopeDebugNode capture(Rope rope) {
        return captureNode(rope.getRoot());
    }

    private static RopeDebugNode captureNode(RopeNode node) {

        if (node == null) {
            return null;
        }
        if (node instanceof RopeLeaf leaf) {
            return new RopeDebugNode(
                    RopeDebugNode.NodeType.LEAF,
                    leaf.length(),
                    leaf.height(),
                    null,
                    leaf.getText(),
                    null,
                    null
            );
        }
        if (node instanceof RopeBranch branch) {
            return new RopeDebugNode(
                    RopeDebugNode.NodeType.BRANCH,
                    branch.length(),
                    branch.height(),
                    branch.getWeight(),
                    null,
                    captureNode(branch.getLeft()),
                    captureNode(branch.getRight())
            );
        }
        throw new IllegalStateException("Unknown Rope node type");
    }
}