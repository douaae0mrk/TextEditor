
package com.texteditor.ui;

import com.texteditor.benchmark.BenchmarkResult;
import javafx.application.Platform;
import javafx.scene.chart.XYChart;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BenchmarkViewTest {

    @TempDir
    Path tempDirectory;

    @BeforeAll
    static void initializeJavaFX() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        try {

            Platform.startup(latch::countDown);

        } catch (IllegalStateException e) {

            Platform.runLater(latch::countDown);
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
    }

    private void runOnFxThread(Runnable action)
            throws Exception {

        FutureTask<Void> task =
                new FutureTask<>(action, null);

        Platform.runLater(task);

        task.get(10, TimeUnit.SECONDS);
    }

    private BenchmarkResult result(
            String name,
            double score) {

        return result(name, 5242880, score);
    }

    private BenchmarkResult result(
            String name,
            int documentSize,
            double score) {

        return new BenchmarkResult(
                name,
                documentSize,
                score,
                0,
                "ns/op"
        );
    }

    private List<BenchmarkResult> sampleResults() {

        return List.of(
                result(
                        "benchmarkRopeSingleCharInsert",
                        6732.265
                ),
                result(
                        "benchmarkStringBuilderSingleCharInsert",
                        155922.333
                ),
                result(
                        "benchmarkRopeDelete",
                        12555.601
                ),
                result(
                        "benchmarkStringBuilderDelete",
                        175690.326
                )
        );
    }

    private List<BenchmarkResult> scalingResults() {

        return List.of(
                result(
                        "benchmarkRopeSingleCharInsert",
                        100000,
                        3000
                ),
                result(
                        "benchmarkStringBuilderSingleCharInsert",
                        100000,
                        20000
                ),
                result(
                        "benchmarkRopeSingleCharInsert",
                        10000,
                        2000
                ),
                result(
                        "benchmarkStringBuilderSingleCharInsert",
                        10000,
                        5000
                ),
                result(
                        "benchmarkRopeSingleCharInsert",
                        1000000,
                        5000
                ),
                result(
                        "benchmarkStringBuilderSingleCharInsert",
                        1000000,
                        80000
                )
        );
    }

    private int pointCount(
            BenchmarkView view, int seriesIndex) {

        return view.getChart()
                .getData().get(seriesIndex)
                .getData().size();
    }

    private String xValue(
            BenchmarkView view,
            int seriesIndex,
            int pointIndex) {

        return view.getChart()
                .getData().get(seriesIndex)
                .getData().get(pointIndex)
                .getXValue();
    }

    private double yValue(
            BenchmarkView view,
            int seriesIndex,
            int pointIndex) {

        return view.getChart()
                .getData().get(seriesIndex)
                .getData().get(pointIndex)
                .getYValue()
                .doubleValue();
    }

    @Test
    void shouldCreateTwoChartSeries() throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(sampleResults());

            assertEquals(
                    2,
                    view.getChart().getData().size()
            );

            assertEquals(
                    "Rope",
                    view.getChart().getData().get(0).getName()
            );

            assertEquals(
                    "StringBuilder",
                    view.getChart().getData().get(1).getName()
            );
        });
    }

    @Test
    void shouldDisplayCorrectExecutionTimes()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(List.of(
                    result("benchmarkRopeDelete", 100000),
                    result("benchmarkStringBuilderDelete", 200000)
            ));

            assertEquals(
                    100.0,
                    yValue(view, 0, 0),
                    0.000001
            );

            assertEquals(
                    200.0,
                    yValue(view, 1, 0),
                    0.000001
            );
        });
    }

    @Test
    void shouldExcludeOperationsWithoutMatchingBenchmark()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(List.of(
                    result("benchmarkRopeDelete", 100),
                    result("benchmarkStringBuilderDelete", 200),
                    result("benchmarkRopeSnapshot", 400)
            ));

            assertEquals(1, pointCount(view, 0));
            assertEquals(1, pointCount(view, 1));
        });
    }

    @Test
    void shouldReplacePreviousResults() throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(sampleResults());

            view.setResults(List.of(
                    result("benchmarkRopeDelete", 100),
                    result("benchmarkStringBuilderDelete", 200)
            ));

            assertEquals(
                    2,
                    view.getChart().getData().size()
            );

            assertEquals(1, pointCount(view, 0));
        });
    }

    @Test
    void shouldHandleEmptyResults() throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(sampleResults());
            view.setResults(List.of());

            assertTrue(
                    view.getChart().getData().isEmpty()
            );
        });
    }

    @Test
    void shouldNotCompareDifferentDocumentSizes()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(List.of(
                    result(
                            "benchmarkRopeDelete",
                            1000,
                            100
                    ),
                    result(
                            "benchmarkStringBuilderDelete",
                            5000,
                            200
                    )
            ));

            assertTrue(
                    view.getChart().getData().isEmpty()
            );
        });
    }

    @Test
    void shouldFilterBySelectedOperation()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(sampleResults());

            view.setOperationFilter("Delete");

            assertEquals(1, pointCount(view, 0));
            assertEquals(1, pointCount(view, 1));

            assertEquals(
                    "Delete",
                    xValue(view, 0, 0)
            );
        });
    }

    @Test
    void shouldRestoreAllOperationsAfterFiltering()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(sampleResults());

            view.setOperationFilter("Delete");

            view.setOperationFilter("All operations");

            assertEquals(2, pointCount(view, 0));
            assertEquals(2, pointCount(view, 1));
        });
    }

    @Test
    void shouldFilterByOperationCategory()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(List.of(
                    result("benchmarkRopeDelete", 100),
                    result("benchmarkStringBuilderDelete", 200),
                    result("benchmarkRopeCharAt", 50),
                    result("benchmarkStringBuilderCharAt", 5)
            ));

            view.setOperationFilter("Reading operations");

            assertEquals(1, pointCount(view, 0));

            assertEquals(
                    "Character access",
                    xValue(view, 0, 0)
            );

            view.setOperationFilter("Editing operations");

            assertEquals(1, pointCount(view, 0));

            assertEquals(
                    "Delete",
                    xValue(view, 0, 0)
            );
        });
    }

    // Scalability comparison tests

    @Test
    void shouldDisplayScalingAcrossMultipleSizes()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(scalingResults());

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            view.setScalingOperation("Char insert");

            assertEquals(
                    2,
                    view.getChart().getData().size()
            );

            assertEquals(3, pointCount(view, 0));
            assertEquals(3, pointCount(view, 1));

            assertEquals(
                    "Document size (characters)",
                    view.getChart().getXAxis().getLabel()
            );
        });
    }

    @Test
    void shouldSortScalingResultsByDocumentSize()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(scalingResults());

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            List<String> documentSizes = view.getChart()
                    .getData().get(0)
                    .getData().stream()
                    .map(XYChart.Data::getXValue)
                    .toList();

            assertEquals(
                    List.of(
                            "10,000",
                            "100,000",
                            "1,000,000"
                    ),
                    documentSizes
            );

            assertEquals(
                    2.0,
                    yValue(view, 0, 0),
                    0.000001
            );

            assertEquals(
                    3.0,
                    yValue(view, 0, 1),
                    0.000001
            );

            assertEquals(
                    5.0,
                    yValue(view, 0, 2),
                    0.000001
            );
        });
    }

    @Test
    void shouldExcludeUnmatchedDocumentSizes()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(List.of(
                    result(
                            "benchmarkRopeSingleCharInsert",
                            10000,
                            2000
                    ),
                    result(
                            "benchmarkStringBuilderSingleCharInsert",
                            10000,
                            5000
                    ),
                    result(
                            "benchmarkRopeSingleCharInsert",
                            100000,
                            3000
                    ),
                    result(
                            "benchmarkStringBuilderSingleCharInsert",
                            1000000,
                            80000
                    )
            ));

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            assertEquals(1, pointCount(view, 0));
            assertEquals(1, pointCount(view, 1));

            assertEquals(
                    "10,000",
                    xValue(view, 0, 0)
            );
        });
    }

    @Test
    void shouldChangeScalingOperation()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(List.of(
                    result(
                            "benchmarkRopeSingleCharInsert",
                            10000,
                            2000
                    ),
                    result(
                            "benchmarkStringBuilderSingleCharInsert",
                            10000,
                            5000
                    ),
                    result(
                            "benchmarkRopeDelete",
                            10000,
                            8000
                    ),
                    result(
                            "benchmarkStringBuilderDelete",
                            10000,
                            16000
                    )
            ));

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            view.setScalingOperation("Delete");

            assertEquals(
                    8.0,
                    yValue(view, 0, 0),
                    0.000001
            );

            assertEquals(
                    16.0,
                    yValue(view, 1, 0),
                    0.000001
            );
        });
    }

    @Test
    void shouldRestoreOperationComparisonAfterScaling()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(scalingResults());

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            assertEquals(3, pointCount(view, 0));

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.OPERATIONS
            );

            view.setDocumentSize(10000);

            assertEquals(
                    "Operation",
                    view.getChart().getXAxis().getLabel()
            );

            assertEquals(1, pointCount(view, 0));

            assertEquals(
                    "Char insert",
                    xValue(view, 0, 0)
            );

            assertEquals(
                    2.0,
                    yValue(view, 0, 0),
                    0.000001
            );
        });
    }

    @Test
    void shouldHandleEmptyScalingResults()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(scalingResults());

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            assertFalse(
                    view.getChart().getData().isEmpty()
            );

            view.setResults(List.of());

            assertTrue(
                    view.getChart().getData().isEmpty()
            );
        });
    }

    // Bundled reference results tests

    @Test
    void shouldAutomaticallyLoadOriginalReferenceResults()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            assertTrue(view.isUsingReferenceResults());

            assertEquals(
                    2,
                    view.getChart().getData().size()
            );

            assertEquals(9, pointCount(view, 0));
            assertEquals(9, pointCount(view, 1));

            assertTrue(
                    view.getSourceDescription()
                            .contains("Original 5 MiB")
            );

            assertEquals(
                    "Char insert",
                    xValue(view, 0, 0)
            );

            assertEquals(
                    6.732265,
                    yValue(view, 0, 0),
                    0.000001
            );
        });
    }

    @Test
    void shouldSwitchToBundledScalingDataset()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            assertTrue(view.isUsingReferenceResults());

            assertEquals(6, pointCount(view, 0));
            assertEquals(6, pointCount(view, 1));

            assertEquals(
                    "10,240",
                    xValue(view, 0, 0)
            );

            assertEquals(
                    "5,242,880",
                    xValue(view, 0, 5)
            );

            assertTrue(
                    view.getSourceDescription()
                            .contains("scaling experiment")
            );

            assertEquals(
                    6.911317,
                    yValue(view, 0, 5),
                    0.000001
            );

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.OPERATIONS
            );

            assertEquals(9, pointCount(view, 0));

            assertEquals(
                    6.732265,
                    yValue(view, 0, 0),
                    0.000001
            );
        });
    }

    @Test
    void shouldKeepCustomResultsWhenSwitchingModes()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(scalingResults());

            assertFalse(view.isUsingReferenceResults());

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            assertEquals(3, pointCount(view, 0));

            assertEquals(
                    "10,000",
                    xValue(view, 0, 0)
            );

            assertEquals(
                    2.0,
                    yValue(view, 0, 0),
                    0.000001
            );

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.OPERATIONS
            );

            view.setDocumentSize(10000);

            assertEquals(
                    2.0,
                    yValue(view, 0, 0),
                    0.000001
            );

            assertFalse(view.isUsingReferenceResults());
        });
    }

    @Test
    void shouldRestoreBundledResultsAfterCustomResults()
            throws Exception {

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            view.setResults(scalingResults());

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.SCALABILITY
            );

            assertFalse(view.isUsingReferenceResults());

            assertEquals(3, pointCount(view, 0));

            view.restoreReferenceResults();

            assertTrue(view.isUsingReferenceResults());

            assertEquals(6, pointCount(view, 0));

            assertEquals(
                    "10,240",
                    xValue(view, 0, 0)
            );

            view.setComparisonMode(
                    BenchmarkView.ComparisonMode.OPERATIONS
            );

            assertEquals(9, pointCount(view, 0));

            assertTrue(
                    view.getSourceDescription()
                            .contains("Original 5 MiB")
            );
        });
    }

    @Test
    void shouldLoadExternalJsonInsteadOfReferenceResults()
            throws Exception {

        Path path = tempDirectory.resolve("custom.json");

        Files.writeString(path, """
                [
                  {
                    "benchmark": "benchmarkRopeDelete",
                    "mode": "avgt",
                    "params": {
                      "documentSize": "10240"
                    },
                    "primaryMetric": {
                      "score": 1000,
                      "scoreError": 100,
                      "scoreUnit": "ns/op"
                    }
                  },
                  {
                    "benchmark": "benchmarkStringBuilderDelete",
                    "mode": "avgt",
                    "params": {
                      "documentSize": "10240"
                    },
                    "primaryMetric": {
                      "score": 3000,
                      "scoreError": 200,
                      "scoreUnit": "ns/op"
                    }
                  }
                ]
                """);

        runOnFxThread(() -> {

            BenchmarkView view = new BenchmarkView();

            assertDoesNotThrow(
                    () -> view.loadResults(path)
            );

            assertFalse(view.isUsingReferenceResults());

            assertEquals(1, pointCount(view, 0));
            assertEquals(1, pointCount(view, 1));

            assertEquals(
                    "Delete",
                    xValue(view, 0, 0)
            );

            assertEquals(
                    1.0,
                    yValue(view, 0, 0),
                    0.000001
            );

            assertEquals(
                    3.0,
                    yValue(view, 1, 0),
                    0.000001
            );

            assertTrue(
                    view.getSourceDescription()
                            .contains("custom.json")
            );
        });
    }
}
