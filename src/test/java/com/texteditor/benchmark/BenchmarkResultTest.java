package com.texteditor.benchmark;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BenchmarkResultTest {

    @Test
    void shouldConvertNanosecondsToMilliseconds() {

        BenchmarkResult result = new BenchmarkResult(
                "benchmarkRopeSnapshot",
                5242880,
                403850.826,
                76820.063,
                "ns/op"
        );

        assertEquals(
                0.403850826,
                result.scoreInMilliseconds(),
                0.000001
        );
    }

    @Test
    void shouldConvertMicrosecondsToMilliseconds() {

        BenchmarkResult result = new BenchmarkResult(
                "benchmark",
                5242880,
                500,
                10,
                "us/op"
        );

        assertEquals(
                0.5,
                result.scoreInMilliseconds(),
                0.000001
        );
    }

    @Test
    void shouldPreserveMilliseconds() {

        BenchmarkResult result = new BenchmarkResult(
                "benchmark",
                5242880,
                2.5,
                0.1,
                "ms/op"
        );

        assertEquals(
                2.5,
                result.scoreInMilliseconds(),
                0.000001
        );
    }

    @Test
    void shouldConvertErrorToMilliseconds() {

        BenchmarkResult result = new BenchmarkResult(
                "benchmark",
                5242880,
                403850.826,
                76820.063,
                "ns/op"
        );

        assertEquals(
                0.076820063,
                result.errorInMilliseconds(),
                0.000001
        );
    }

    @Test
    void shouldCalculateSpeedup() {

        BenchmarkResult rope = new BenchmarkResult(
                "benchmarkRopeSingleCharInsert",
                5242880,
                6732.265,
                3473.234,
                "ns/op"
        );

        BenchmarkResult builder = new BenchmarkResult(
                "benchmarkStringBuilderSingleCharInsert",
                5242880,
                155922.333,
                38048.042,
                "ns/op"
        );

        assertEquals(
                23.16,
                rope.speedupComparedTo(builder),
                0.01
        );
    }

    @Test
    void shouldCalculateSpeedupWithDifferentUnits() {

        BenchmarkResult rope = new BenchmarkResult(
                "rope", 5242880, 500, 10, "us/op"
        );

        BenchmarkResult builder = new BenchmarkResult(
                "builder", 5242880, 2, 0.1, "ms/op"
        );

        assertEquals(
                4.0,
                rope.speedupComparedTo(builder),
                0.000001
        );
    }

    @Test
    void shouldRejectUnsupportedUnits() {

        BenchmarkResult result = new BenchmarkResult(
                "benchmark", 5242880, 100, 5, "ops/s"
        );

        assertThrows(
                IllegalArgumentException.class,
                result::scoreInMilliseconds
        );
    }

    @Test
    void shouldRejectComparisonOfDifferentDocumentSizes() {

        BenchmarkResult rope = new BenchmarkResult(
                "rope", 1000, 500, 10, "ns/op"
        );

        BenchmarkResult builder = new BenchmarkResult(
                "builder", 5000, 1000, 20, "ns/op"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> rope.speedupComparedTo(builder)
        );
    }
}