
package com.texteditor.ui;

import com.texteditor.benchmark.BenchmarkResult;
import com.texteditor.benchmark.BenchmarkResultLoader;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BenchmarkView extends VBox {

    private static final String ORIGINAL_RESOURCE =
            "/benchmarks/reference-5mb.json";

    private static final String SCALING_RESOURCE =
            "/benchmarks/reference-scaling.json";

    private static final List<String> OPERATIONS = List.of(
            "SingleCharInsert",
            "Delete",
            "Insert",
            "Concatenate",
            "Construction",
            "CharAt",
            "Substring",
            "Length",
            "ToString"
    );

    private static final List<String> EDITING_OPERATIONS =
            List.of(
                    "SingleCharInsert",
                    "Delete",
                    "Insert",
                    "Concatenate"
            );

    private static final List<String> READING_OPERATIONS =
            List.of(
                    "CharAt",
                    "Substring",
                    "Length",
                    "ToString"
            );

    private static final String ALL_OPERATIONS =
            "All operations";

    private static final String EDITING_FILTER =
            "Editing operations";

    private static final String READING_FILTER =
            "Reading operations";

    public enum ComparisonMode {
        OPERATIONS,
        SCALABILITY
    }

    private final LineChart<String, Number> chart;
    private final CategoryAxis xAxis;

    private final ComboBox<ComparisonMode> modeSelector;
    private final ComboBox<Integer> documentSizeSelector;
    private final ComboBox<String> operationSelector;
    private final ComboBox<String> scalingOperationSelector;

    private final HBox documentSizeControls;
    private final HBox operationControls;
    private final HBox scalingControls;

    private final TableView<Comparison> table;

    private final TableColumn<Comparison, String>
            comparisonColumn;

    private final Label statusLabel;
    private final Label sourceLabel;

    private List<BenchmarkResult> originalReferenceResults =
            List.of();

    private List<BenchmarkResult> scalingReferenceResults =
            List.of();

    private List<BenchmarkResult> results = List.of();

    private boolean referencesLoaded;
    private boolean usingReferenceResults;
    private boolean updatingSelectors;

    public BenchmarkView() {

        setSpacing(12);
        setPadding(new Insets(16));

        getStyleClass().add("benchmark-view");

        Label title = new Label("Performance Comparison");
        title.getStyleClass().add("benchmark-title");

        Button importButton =
                new Button("Import JMH Results");

        importButton.getStyleClass().add("primary-button");
        importButton.setOnAction(
                event -> chooseResultsFile()
        );

        Button referenceButton =
                new Button("Restore Reference Results");

        referenceButton.setOnAction(
                event -> restoreReferenceResults()
        );

        modeSelector = new ComboBox<>();

        modeSelector.getItems().addAll(
                ComparisonMode.OPERATIONS,
                ComparisonMode.SCALABILITY
        );

        modeSelector.setValue(ComparisonMode.OPERATIONS);

        documentSizeSelector = new ComboBox<>();

        operationSelector = new ComboBox<>();

        operationSelector.getItems().addAll(
                ALL_OPERATIONS,
                EDITING_FILTER,
                READING_FILTER
        );

        for (String operation : OPERATIONS) {

            operationSelector.getItems().add(
                    operationLabel(operation)
            );
        }

        operationSelector.setValue(ALL_OPERATIONS);

        scalingOperationSelector = new ComboBox<>();

        for (String operation : OPERATIONS) {

            scalingOperationSelector.getItems().add(
                    operationLabel(operation)
            );
        }

        scalingOperationSelector.setValue(
                operationLabel("SingleCharInsert")
        );

        documentSizeControls = new HBox(
                8,
                new Label("Document size:"),
                documentSizeSelector
        );

        operationControls = new HBox(
                8,
                new Label("Operation:"),
                operationSelector
        );

        scalingControls = new HBox(
                8,
                new Label("Scaling operation:"),
                scalingOperationSelector
        );

        documentSizeControls.setAlignment(Pos.CENTER_LEFT);
        operationControls.setAlignment(Pos.CENTER_LEFT);
        scalingControls.setAlignment(Pos.CENTER_LEFT);

        HBox mainControls = new HBox(
                12,
                importButton,
                referenceButton
        );

        mainControls.setAlignment(Pos.CENTER_LEFT);
        mainControls.getStyleClass().add("benchmark-actions");

        HBox modeControls = new HBox(
                8,
                new Label("Comparison mode:"),
                modeSelector
        );

        modeControls.setAlignment(Pos.CENTER_LEFT);
        modeControls.getStyleClass().add("benchmark-filters");

        HBox filterControls = new HBox(
                12,
                documentSizeControls,
                operationControls,
                scalingControls
        );

        filterControls.setAlignment(Pos.CENTER_LEFT);
        filterControls.getStyleClass().add("benchmark-filters");

        sourceLabel = new Label("No dataset loaded");
        sourceLabel.setWrapText(true);
        sourceLabel.getStyleClass().add("benchmark-source");

        statusLabel = new Label("No benchmark results loaded");
        statusLabel.setWrapText(true);
        statusLabel.getStyleClass().add("benchmark-status");

        xAxis = new CategoryAxis();
        xAxis.setLabel("Operation");
        xAxis.setAnimated(false);

        NumberAxis yAxis = new NumberAxis();

        yAxis.setLabel("Average execution time (µs/op)");
        yAxis.setAutoRanging(true);
        yAxis.setForceZeroInRange(true);
        yAxis.setAnimated(false);

        chart = new LineChart<>(xAxis, yAxis);

        chart.setTitle("Rope vs StringBuilder");
        chart.setAnimated(false);
        chart.setCreateSymbols(true);
        chart.setLegendVisible(true);
        chart.setPrefHeight(350);

        table = new TableView<>();

        comparisonColumn = new TableColumn<>("Operation");

        configureTable();

        table.setPrefHeight(300);

        modeSelector.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    updateModeControls();

                    if (usingReferenceResults) {

                        activateReferenceDataset();

                    } else {

                        refreshComparison();
                    }
                }
        );

        documentSizeSelector.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshComparison()
        );

        operationSelector.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshComparison()
        );

        scalingOperationSelector.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        refreshComparison()
        );

        getChildren().addAll(
                title,
                mainControls,
                modeControls,
                filterControls,
                sourceLabel,
                statusLabel,
                chart,
                table
        );

        updateModeControls();

        restoreReferenceResults();
    }

    public void restoreReferenceResults() {

        try {

            if (!referencesLoaded) {

                List<BenchmarkResult> original =
                        BenchmarkResultLoader.loadResource(
                                ORIGINAL_RESOURCE
                        );

                List<BenchmarkResult> scaling =
                        BenchmarkResultLoader.loadResource(
                                SCALING_RESOURCE
                        );

                originalReferenceResults = original;
                scalingReferenceResults = scaling;

                referencesLoaded = true;
            }

            usingReferenceResults = true;

            activateReferenceDataset();

        } catch (IOException | IllegalArgumentException e) {

            statusLabel.setText(
                    "Could not load reference results: "
                            + e.getMessage()
            );
        }
    }

    private void activateReferenceDataset() {

        if (modeSelector.getValue()
                == ComparisonMode.SCALABILITY) {

            sourceLabel.setText(
                    "Source: Bundled scaling experiment "
                            + "(pre-recorded measurements)"
            );

            applyResults(scalingReferenceResults);

        } else {

            sourceLabel.setText(
                    "Source: Original 5 MiB reference benchmark "
                            + "(pre-recorded measurements)"
            );

            applyResults(originalReferenceResults);
        }
    }

    public void loadResults(Path path) throws IOException {

        List<BenchmarkResult> imported =
                BenchmarkResultLoader.load(path);

        setResults(imported);

        sourceLabel.setText(
                "Source: Imported file - "
                        + path.getFileName()
        );
    }

    public void setResults(List<BenchmarkResult> results) {

        List<BenchmarkResult> copy = List.copyOf(results);

        usingReferenceResults = false;

        sourceLabel.setText(
                "Source: Custom benchmark results"
        );

        applyResults(copy);
    }

    private void applyResults(
            List<BenchmarkResult> newResults) {

        this.results = List.copyOf(newResults);

        List<Integer> documentSizes = results.stream()
                .map(BenchmarkResult::documentSize)
                .distinct()
                .sorted()
                .toList();

        updatingSelectors = true;

        try {

            documentSizeSelector.getItems().setAll(
                    documentSizes
            );

            if (documentSizes.isEmpty()) {

                documentSizeSelector.setValue(null);

            } else {

                documentSizeSelector.setValue(
                        documentSizes.get(
                                documentSizes.size() - 1
                        )
                );
            }

        } finally {

            updatingSelectors = false;
        }

        refreshComparison();
    }

    public void setComparisonMode(ComparisonMode mode) {

        if (mode == null) {

            throw new IllegalArgumentException(
                    "Comparison mode must not be null"
            );
        }

        modeSelector.setValue(mode);
    }

    public void setDocumentSize(int documentSize) {

        if (!documentSizeSelector.getItems()
                .contains(documentSize)) {

            throw new IllegalArgumentException(
                    "Unknown document size: " + documentSize
            );
        }

        documentSizeSelector.setValue(documentSize);
    }

    public void setOperationFilter(String filter) {

        if (!operationSelector.getItems().contains(filter)) {

            throw new IllegalArgumentException(
                    "Unknown operation filter: " + filter
            );
        }

        operationSelector.setValue(filter);
    }

    public void setScalingOperation(String operation) {

        if (!scalingOperationSelector.getItems()
                .contains(operation)) {

            throw new IllegalArgumentException(
                    "Unknown scaling operation: " + operation
            );
        }

        scalingOperationSelector.setValue(operation);
    }

    private void updateModeControls() {

        boolean scaling =
                modeSelector.getValue()
                        == ComparisonMode.SCALABILITY;

        documentSizeControls.setVisible(!scaling);
        documentSizeControls.setManaged(!scaling);

        operationControls.setVisible(!scaling);
        operationControls.setManaged(!scaling);

        scalingControls.setVisible(scaling);
        scalingControls.setManaged(scaling);

        if (scaling) {

            xAxis.setLabel("Document size (characters)");

            comparisonColumn.setText("Document size");

        } else {

            xAxis.setLabel("Operation");

            comparisonColumn.setText("Operation");
        }
    }

    private boolean matchesOperationFilter(
            String operation) {

        String filter = operationSelector.getValue();

        if (filter == null || ALL_OPERATIONS.equals(filter)) {
            return true;
        }

        return switch (filter) {

            case EDITING_FILTER ->
                    EDITING_OPERATIONS.contains(operation);

            case READING_FILTER ->
                    READING_OPERATIONS.contains(operation);

            default ->
                    operationLabel(operation).equals(filter);
        };
    }

    private void refreshComparison() {

        if (updatingSelectors) {
            return;
        }

        chart.getData().clear();
        table.getItems().clear();

        if (results.isEmpty()) {

            statusLabel.setText(
                    "No benchmark results loaded"
            );

            return;
        }

        if (modeSelector.getValue()
                == ComparisonMode.SCALABILITY) {

            refreshScalabilityComparison();

        } else {

            refreshOperationComparison();
        }
    }

    private void refreshOperationComparison() {

        Integer documentSize = documentSizeSelector.getValue();

        if (documentSize == null) {

            statusLabel.setText(
                    "No document size selected"
            );

            return;
        }

        chart.setTitle("Rope vs StringBuilder");

        Map<String, BenchmarkResult> indexedResults =
                indexResultsForSize(documentSize);

        List<Comparison> comparisons = new ArrayList<>();

        for (String operation : OPERATIONS) {

            if (!matchesOperationFilter(operation)) {
                continue;
            }

            BenchmarkResult rope = indexedResults.get(
                    "benchmarkRope" + operation
            );

            BenchmarkResult builder = indexedResults.get(
                    "benchmarkStringBuilder" + operation
            );

            Comparison comparison = createComparison(
                    operationLabel(operation),
                    rope,
                    builder
            );

            if (comparison != null) {
                comparisons.add(comparison);
            }
        }

        displayComparisons(comparisons);

        if (comparisons.isEmpty()) {

            statusLabel.setText(
                    "No comparable benchmarks for the selected filters"
            );

        } else {

            statusLabel.setText(String.format(
                    Locale.US,
                    "%,d characters | %d comparable operations",
                    documentSize,
                    comparisons.size()
            ));
        }
    }

    private void refreshScalabilityComparison() {

        String selectedOperation =
                scalingOperationSelector.getValue();

        if (selectedOperation == null) {

            statusLabel.setText(
                    "No scaling operation selected"
            );

            return;
        }

        String operation = OPERATIONS.stream()
                .filter(candidate ->
                        operationLabel(candidate)
                                .equals(selectedOperation))
                .findFirst()
                .orElse(null);

        if (operation == null) {
            return;
        }

        chart.setTitle(
                "Scalability: " + selectedOperation
        );

        List<Integer> documentSizes = results.stream()
                .map(BenchmarkResult::documentSize)
                .distinct()
                .sorted()
                .toList();

        Map<Integer, BenchmarkResult> ropeResults =
                new HashMap<>();

        Map<Integer, BenchmarkResult> builderResults =
                new HashMap<>();

        String ropeName = "benchmarkRope" + operation;

        String builderName =
                "benchmarkStringBuilder" + operation;

        for (BenchmarkResult result : results) {

            if (ropeName.equals(result.benchmarkName())) {

                ropeResults.put(
                        result.documentSize(),
                        result
                );

            } else if (builderName.equals(
                    result.benchmarkName())) {

                builderResults.put(
                        result.documentSize(),
                        result
                );
            }
        }

        List<Comparison> comparisons = new ArrayList<>();

        for (int documentSize : documentSizes) {

            BenchmarkResult rope =
                    ropeResults.get(documentSize);

            BenchmarkResult builder =
                    builderResults.get(documentSize);

            Comparison comparison = createComparison(
                    String.format(
                            Locale.US,
                            "%,d",
                            documentSize
                    ),
                    rope,
                    builder
            );

            if (comparison != null) {
                comparisons.add(comparison);
            }
        }

        displayComparisons(comparisons);

        if (comparisons.isEmpty()) {

            statusLabel.setText(
                    "No comparable scaling results for "
                            + selectedOperation
            );

        } else if (comparisons.size() == 1) {

            statusLabel.setText(
                    "Only one document size available. "
                            + "Import scaling results to compare "
                            + "multiple sizes."
            );

        } else {

            statusLabel.setText(String.format(
                    Locale.US,
                    "%s | %d document sizes compared",
                    selectedOperation,
                    comparisons.size()
            ));
        }
    }

    private Map<String, BenchmarkResult> indexResultsForSize(
            int documentSize) {

        Map<String, BenchmarkResult> indexedResults =
                new HashMap<>();

        for (BenchmarkResult result : results) {

            if (result.documentSize() == documentSize) {

                indexedResults.put(
                        result.benchmarkName(),
                        result
                );
            }
        }

        return indexedResults;
    }

    private Comparison createComparison(
            String label,
            BenchmarkResult rope,
            BenchmarkResult builder) {

        if (rope == null || builder == null) {
            return null;
        }

        if (rope.documentSize() != builder.documentSize()) {
            return null;
        }

        double ropeTime =
                rope.scoreInMilliseconds() * 1000;

        double builderTime =
                builder.scoreInMilliseconds() * 1000;

        if (!Double.isFinite(ropeTime)
                || !Double.isFinite(builderTime)
                || ropeTime <= 0
                || builderTime <= 0) {

            return null;
        }

        return new Comparison(
                label,
                ropeTime,
                builderTime,
                rope.speedupComparedTo(builder)
        );
    }

    private void displayComparisons(
            List<Comparison> comparisons) {

        if (comparisons.isEmpty()) {
            return;
        }

        XYChart.Series<String, Number> ropeSeries =
                new XYChart.Series<>();

        ropeSeries.setName("Rope");

        XYChart.Series<String, Number> builderSeries =
                new XYChart.Series<>();

        builderSeries.setName("StringBuilder");

        List<String> categories = comparisons.stream()
                .map(Comparison::label)
                .toList();

        xAxis.setCategories(
                javafx.collections.FXCollections
                        .observableArrayList(categories)
        );

        for (Comparison comparison : comparisons) {

            ropeSeries.getData().add(
                    new XYChart.Data<>(
                            comparison.label(),
                            comparison.ropeTime()
                    )
            );

            builderSeries.getData().add(
                    new XYChart.Data<>(
                            comparison.label(),
                            comparison.builderTime()
                    )
            );
        }

        chart.getData().add(ropeSeries);
        chart.getData().add(builderSeries);

        table.getItems().setAll(comparisons);
    }

    private void configureTable() {

        comparisonColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        cell.getValue().label()
                )
        );

        TableColumn<Comparison, String> ropeColumn =
                new TableColumn<>("Rope (µs)");

        ropeColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        formatTime(cell.getValue().ropeTime())
                )
        );

        TableColumn<Comparison, String> builderColumn =
                new TableColumn<>("StringBuilder (µs)");

        builderColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        formatTime(cell.getValue().builderTime())
                )
        );

        TableColumn<Comparison, String> speedupColumn =
                new TableColumn<>("Rope speedup");

        speedupColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        String.format(
                                Locale.US,
                                "%.2f×",
                                cell.getValue().speedup()
                        )
                )
        );

        table.getColumns().add(comparisonColumn);
        table.getColumns().add(ropeColumn);
        table.getColumns().add(builderColumn);
        table.getColumns().add(speedupColumn);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        comparisonColumn.setSortable(false);
        ropeColumn.setSortable(false);
        builderColumn.setSortable(false);
        speedupColumn.setSortable(false);
    }

    private void chooseResultsFile() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Import JMH Benchmark Results");

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "JSON files",
                        "*.json"
                )
        );

        File file = chooser.showOpenDialog(
                getScene() == null
                        ? null
                        : getScene().getWindow()
        );

        if (file == null) {
            return;
        }

        try {

            loadResults(file.toPath());

        } catch (IOException | IllegalArgumentException e) {

            statusLabel.setText(
                    "Could not load benchmark results: "
                            + e.getMessage()
            );
        }
    }

    private static String operationLabel(String operation) {

        return switch (operation) {

            case "SingleCharInsert" -> "Char insert";
            case "CharAt" -> "Character access";

            default -> operation;
        };
    }

    private static String formatTime(double time) {

        return String.format(Locale.US, "%.6f", time);
    }

    public LineChart<String, Number> getChart() {
        return chart;
    }

    public boolean isUsingReferenceResults() {
        return usingReferenceResults;
    }

    public String getSourceDescription() {
        return sourceLabel.getText();
    }

    private record Comparison(
            String label,
            double ropeTime,
            double builderTime,
            double speedup
    ) {
    }
}
