package com.texteditor.debug;

public record RopeDebugNode(
        NodeType type,
        int length,
        int height,
        Integer weight,
        String text,
        RopeDebugNode left,
        RopeDebugNode right
) {
    public enum NodeType {
        LEAF,
        BRANCH
    }

    public boolean isLeaf() {
        return type == NodeType.LEAF;
    }
}