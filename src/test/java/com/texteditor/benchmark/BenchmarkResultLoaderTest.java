
package com.texteditor.benchmark;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class BenchmarkResultLoaderTest {

    @TempDir
    Path tempDirectory;

    private Path writeJson(String json)
            throws IOException {

        Path path = tempDirectory.resolve("results.json");

        Files.writeString(path, json);

        return path;
    }

    private String benchmarkJson(
            String name,
            String mode,
            int size,
            double score,
            double error) {

        return """
                {
                  "benchmark": "com.texteditor.benchmark.RopeBenchmark.%s",
                  "mode": "%s",
                  "params": {
                    "documentSize": "%d"
                  },
                  "primaryMetric": {
                    "score": %s,
                    "scoreError": %s,
                    "scoreUnit": "ns/op"
                  }
                }
                """.formatted(
                name,
                mode,
                size,
                Double.toString(score),
                Double.toString(error)
        );
    }

    @Test
    void shouldLoadSingleBenchmark() throws IOException {

        Path path = writeJson(
                "[" + benchmarkJson(
                        "benchmarkRopeDelete",
                        "avgt",
                        5242880,
                        12555.601,
                        7480.060
                ) + "]"
        );

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(path);

        assertEquals(1, results.size());

        BenchmarkResult result = results.get(0);

        assertEquals(
                "benchmarkRopeDelete",
                result.benchmarkName()
        );

        assertEquals(5242880, result.documentSize());
        assertEquals(12555.601, result.score(), 0.000001);
        assertEquals(7480.060, result.error(), 0.000001);
        assertEquals("ns/op", result.unit());
    }

    @Test
    void shouldLoadMultipleBenchmarks() throws IOException {

        Path path = writeJson(
                "[" +
                        benchmarkJson(
                                "benchmarkRopeDelete",
                                "avgt",
                                5242880,
                                100,
                                10
                        ) + "," +
                        benchmarkJson(
                                "benchmarkStringBuilderDelete",
                                "avgt",
                                5242880,
                                200,
                                20
                        ) +
                        "]"
        );

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(path);

        assertEquals(2, results.size());

        assertEquals(
                "benchmarkRopeDelete",
                results.get(0).benchmarkName()
        );

        assertEquals(
                "benchmarkStringBuilderDelete",
                results.get(1).benchmarkName()
        );
    }

    @Test
    void shouldHandleEmptyArray() throws IOException {

        Path path = writeJson("[]");

        assertTrue(
                BenchmarkResultLoader.load(path).isEmpty()
        );
    }

    @Test
    void shouldRejectMalformedJson() throws IOException {

        Path path = writeJson("[{invalid json}]");

        assertThrows(
                IllegalArgumentException.class,
                () -> BenchmarkResultLoader.load(path)
        );
    }

    @Test
    void shouldRejectMissingRequiredFields()
            throws IOException {

        Path path = writeJson("""
                [
                  {
                    "benchmark": "benchmarkRopeDelete",
                    "mode": "avgt"
                  }
                ]
                """);

        assertThrows(
                IllegalArgumentException.class,
                () -> BenchmarkResultLoader.load(path)
        );
    }

    @Test
    void shouldRejectNonexistentFile() {

        Path path = tempDirectory.resolve("missing.json");

        assertThrows(
                IOException.class,
                () -> BenchmarkResultLoader.load(path)
        );
    }

    @Test
    void shouldIgnoreNonAverageTimeBenchmarks()
            throws IOException {

        Path path = writeJson(
                "[" +
                        benchmarkJson(
                                "benchmarkRopeDelete",
                                "avgt",
                                5242880,
                                100,
                                10
                        ) + "," +
                        benchmarkJson(
                                "benchmarkRopeInsert",
                                "thrpt",
                                5242880,
                                200,
                                20
                        ) +
                        "]"
        );

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(path);

        assertEquals(1, results.size());

        assertEquals(
                "benchmarkRopeDelete",
                results.get(0).benchmarkName()
        );
    }

    @Test
    void shouldReturnImmutableResults()
            throws IOException {

        Path path = writeJson(
                "[" + benchmarkJson(
                        "benchmarkRopeDelete",
                        "avgt",
                        5242880,
                        100,
                        10
                ) + "]"
        );

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(path);

        assertThrows(
                UnsupportedOperationException.class,
                results::clear
        );
    }

    @Test
    void shouldHandleMissingScoreError()
            throws IOException {

        Path path = writeJson("""
                [
                  {
                    "benchmark": "benchmarkRopeDelete",
                    "mode": "avgt",
                    "params": {
                      "documentSize": "5242880"
                    },
                    "primaryMetric": {
                      "score": 100,
                      "scoreUnit": "ns/op"
                    }
                  }
                ]
                """);

        List<BenchmarkResult> results =
                BenchmarkResultLoader.load(path);

        assertTrue(
                Double.isNaN(results.get(0).error())
        );
    }

    @Test
    void shouldLoadOriginalReferenceResults()
            throws IOException {

        List<BenchmarkResult> results =
                BenchmarkResultLoader.loadResource(
                        "/benchmarks/reference-5mb.json"
                );

        assertEquals(22, results.size());

        assertTrue(
                results.stream().allMatch(
                        result ->
                                result.documentSize() == 5242880
                )
        );
    }

    @Test
    void shouldLoadScalingReferenceResults()
            throws IOException {

        List<BenchmarkResult> results =
                BenchmarkResultLoader.loadResource(
                        "/benchmarks/reference-scaling.json"
                );

        assertEquals(132, results.size());

        Set<Integer> sizes = results.stream()
                .map(BenchmarkResult::documentSize)
                .collect(Collectors.toSet());

        assertEquals(
                Set.of(
                        10240,
                        102400,
                        524288,
                        1048576,
                        2621440,
                        5242880
                ),
                sizes
        );
    }

    @Test
    void shouldRejectMissingResource() {

        assertThrows(
                FileNotFoundException.class,
                () -> BenchmarkResultLoader.loadResource(
                        "/benchmarks/missing.json"
                )
        );
    }

    @Test
    void shouldKeepReferenceExperimentsSeparate()
            throws IOException {

        List<BenchmarkResult> original =
                BenchmarkResultLoader.loadResource(
                        "/benchmarks/reference-5mb.json"
                );

        List<BenchmarkResult> scaling =
                BenchmarkResultLoader.loadResource(
                        "/benchmarks/reference-scaling.json"
                );

        assertEquals(22, original.size());
        assertEquals(132, scaling.size());

        assertNotSame(original, scaling);

        assertTrue(
                scaling.stream().anyMatch(
                        result ->
                                result.documentSize() == 10240
                )
        );

        assertFalse(
                original.stream().anyMatch(
                        result ->
                                result.documentSize() == 10240
                )
        );
    }
}
