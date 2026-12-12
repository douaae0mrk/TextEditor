package com.texteditor.benchmark;

public record BenchmarkResult(
        String benchmarkName,
        int documentSize,
        double score,
        double error,
        String unit
) {

    public double scoreInMilliseconds() {
        return toMilliseconds(score);
    }

    public double errorInMilliseconds() {
        return toMilliseconds(error);
    }

    public double speedupComparedTo(BenchmarkResult other) {

        if (documentSize != other.documentSize()) {
            throw new IllegalArgumentException(
                    "Cannot compare different document sizes"
            );
        }

        double currentTime = scoreInMilliseconds();
        double otherTime = other.scoreInMilliseconds();

        if (!Double.isFinite(currentTime) || !Double.isFinite(otherTime) || currentTime <= 0 || otherTime <= 0) {

            throw new IllegalArgumentException(
                    "Execution times must be finite and positive"
            );
        }

        return otherTime / currentTime;
    }

    private double toMilliseconds(double value) {

        return switch (unit) {
            case "ns/op" -> value / 1_000_000.0;
            case "us/op", "µs/op" -> value / 1_000.0;
            case "ms/op" -> value;
            case "s/op" -> value * 1_000.0;

            default -> throw new IllegalArgumentException(
                    "Unsupported benchmark unit: " + unit
            );
        };
    }
}