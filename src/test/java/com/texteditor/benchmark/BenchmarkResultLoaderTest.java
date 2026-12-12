package com.texteditor.benchmark;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BenchmarkResultLoaderTest {

    @TempDir
    Path tempDir;

    private Path createJsonFile(String content)
            throws IOException {

        Path file = tempDir.resolve("results.json");

        Files.writeString(file, content);

        return file;
    }

    @Test
    void shouldLoadSingleBenchmark() throws IOException {

        Path file = createJsonFile("""
                [
                    {
                        "benchmark": "com.texteditor.benchmark.RopeBenchmark.benchmarkRopeSingleCharInsert",
                        "mode": "avgt",
                        "params": {
                            "documentSize": "5242880"
                        },
                        "primaryMetric": {
                            "score": 6732.265,
                            "scoreError": 3473.234,
                            "scoreUnit": "ns/op"
                        }
                    }
                ]
                """);

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(file);

        assertEquals(1, results.size());

        BenchmarkResult result = results.get(0);

        assertEquals(
                "benchmarkRopeSingleCharInsert",
                result.benchmarkName()
        );

        assertEquals(5242880, result.documentSize());
        assertEquals(6732.265, result.score(), 0.000001);
        assertEquals(3473.234, result.error(), 0.000001);
        assertEquals("ns/op", result.unit());
    }

    @Test
    void shouldLoadMultipleBenchmarks() throws IOException {

        Path file = createJsonFile("""
                [
                    {
                        "benchmark": "com.texteditor.benchmark.RopeBenchmark.benchmarkRopeDelete",
                        "mode": "avgt",
                        "params": {
                            "documentSize": "5242880"
                        },
                        "primaryMetric": {
                            "score": 12555.601,
                            "scoreError": 7480.060,
                            "scoreUnit": "ns/op"
                        }
                    },
                    {
                        "benchmark": "com.texteditor.benchmark.RopeBenchmark.benchmarkStringBuilderDelete",
                        "mode": "avgt",
                        "params": {
                            "documentSize": "5242880"
                        },
                        "primaryMetric": {
                            "score": 175690.326,
                            "scoreError": 37891.689,
                            "scoreUnit": "ns/op"
                        }
                    }
                ]
                """);

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(file);

        assertEquals(2, results.size());

        assertEquals(
                "benchmarkRopeDelete",
                results.get(0).benchmarkName()
        );

        assertEquals(
                "benchmarkStringBuilderDelete",
                results.get(1).benchmarkName()
        );

        assertEquals(
                13.99,
                results.get(0).speedupComparedTo(results.get(1)),
                0.01
        );
    }

    @Test
    void shouldLoadEmptyResults() throws IOException {

        Path file = createJsonFile("[]");

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(file);

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldRejectMalformedJson() throws IOException {

        Path file = createJsonFile("""
                [
                    {
                        "benchmark":
                """);

        assertThrows(
                IllegalArgumentException.class,
                () -> BenchmarkResultLoader.load(file)
        );
    }

    @Test
    void shouldRejectMissingRequiredFields()
            throws IOException {

        Path file = createJsonFile("""
                [
                    {
                        "benchmark": "benchmarkRopeDelete",
                        "mode": "avgt"
                    }
                ]
                """);

        assertThrows(
                IllegalArgumentException.class,
                () -> BenchmarkResultLoader.load(file)
        );
    }

    @Test
    void shouldRejectNonexistentFile() {

        Path file = tempDir.resolve("missing.json");

        assertThrows(
                IOException.class,
                () -> BenchmarkResultLoader.load(file)
        );
    }

    @Test
    void shouldIgnoreThroughputBenchmarks()
            throws IOException {

        Path file = createJsonFile("""
                [
                    {
                        "benchmark": "benchmarkRopeInsert",
                        "mode": "thrpt",
                        "params": {
                            "documentSize": "5242880"
                        },
                        "primaryMetric": {
                            "score": 5000,
                            "scoreError": 100,
                            "scoreUnit": "ops/s"
                        }
                    }
                ]
                """);

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(file);

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldReturnUnmodifiableList()
            throws IOException {

        Path file = createJsonFile("[]");

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(file);

        assertThrows(
                UnsupportedOperationException.class,
                () -> results.add(
                        new BenchmarkResult(
                                "test",
                                100,
                                10,
                                1,
                                "ns/op"
                        )
                )
        );
    }
}