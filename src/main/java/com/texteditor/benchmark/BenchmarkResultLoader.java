package com.texteditor.benchmark;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class BenchmarkResultLoader {
    private static final Gson GSON = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .create();
    private BenchmarkResultLoader() {
    }
    public static List<BenchmarkResult> load(Path path)
            throws IOException {
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonArray array = GSON.fromJson(
                    reader,
                    JsonArray.class
            );
            if (array == null) {
                throw new IllegalArgumentException(
                        "Benchmark results are empty"
                );
            }
            List<BenchmarkResult> results =
                    new ArrayList<>();

            for (JsonElement element : array) {
                JsonObject benchmark =
                        element.getAsJsonObject();
                String mode =
                        benchmark.get("mode").getAsString();
                if (!"avgt".equals(mode)) {
                    continue;
                }
                results.add(parseBenchmark(benchmark));
            }
            return List.copyOf(results);
        } catch (JsonParseException
                 | IllegalStateException
                 | NullPointerException
                 | ClassCastException
                 | NumberFormatException e) {
            throw new IllegalArgumentException("Invalid JMH benchmark results: " + path,e);
        }
    }

    private static BenchmarkResult parseBenchmark(
            JsonObject benchmark) {

        String fullName =
                benchmark.get("benchmark").getAsString();

        String benchmarkName = fullName.substring(fullName.lastIndexOf('.') + 1);
        JsonObject params = benchmark.getAsJsonObject("params");
        int documentSize = params.get("documentSize").getAsInt();
        JsonObject metric =
                benchmark.getAsJsonObject("primaryMetric");

        double score =
                metric.get("score").getAsDouble();

        double error = metric.has("scoreError")
                && !metric.get("scoreError").isJsonNull()
                ? metric.get("scoreError").getAsDouble()
                : Double.NaN;

        String unit =
                metric.get("scoreUnit").getAsString();

        return new BenchmarkResult(
                benchmarkName,
                documentSize,
                score,
                error,
                unit
        );
    }
}