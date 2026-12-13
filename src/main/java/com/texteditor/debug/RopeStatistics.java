package com.texteditor.debug;

public record RopeStatistics(
        int length,
        int height,
        int leafCount,
        int branchCount,
        boolean balanced
) {

    public int totalNodes() {
        return leafCount + branchCount;
    }

    public static RopeStatistics from(RopeDebugNode root) {

        if (root == null) {
            return new RopeStatistics(
                    0, -1, 0, 0, true
            );
        }

        StatisticsAccumulator accumulator =
                new StatisticsAccumulator();

        inspect(root, accumulator);

        return new RopeStatistics(
                root.length(),
                root.height(),
                accumulator.leaves,
                accumulator.branches,
                accumulator.balanced
        );
    }

    private static int inspect(
            RopeDebugNode node,
            StatisticsAccumulator accumulator) {

        if (node == null) {
            return -1;
        }

        if (node.isLeaf()) {
            accumulator.leaves++;
            return 0;
        }

        accumulator.branches++;

        int leftHeight = inspect(node.left(), accumulator);
        int rightHeight = inspect(node.right(), accumulator);

        if (Math.abs(leftHeight - rightHeight) > 1) {
            accumulator.balanced = false;
        }

        return Math.max(leftHeight, rightHeight) + 1;
    }

    private static class StatisticsAccumulator {

        private int leaves = 0;
        private int branches = 0;
        private boolean balanced = true;
    }
}