
package com.texteditor.benchmark;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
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

        try (Reader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            return parseResults(reader, path.toString());
        }
    }

    public static List<BenchmarkResult> loadResource(
            String resourcePath) throws IOException {

        InputStream stream = BenchmarkResultLoader.class
                .getResourceAsStream(resourcePath);

        if (stream == null) {

            throw new FileNotFoundException(
                    "Benchmark resource not found: "
                            + resourcePath
            );
        }

        try (Reader reader = new InputStreamReader(
                stream, StandardCharsets.UTF_8)) {

            return parseResults(reader, resourcePath);
        }
    }

    private static List<BenchmarkResult> parseResults(
            Reader reader, String source) {

        try {

            JsonArray array = GSON.fromJson(
                    reader, JsonArray.class
            );

            if (array == null) {

                throw new IllegalArgumentException(
                        "Empty benchmark results: " + source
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

            throw new IllegalArgumentException(
                    "Invalid JMH benchmark results: "
                            + source,
                    e
            );
        }
    }

    private static BenchmarkResult parseBenchmark(
            JsonObject benchmark) {

        String fullName = benchmark
                .get("benchmark")
                .getAsString();

        String benchmarkName = fullName.substring(
                fullName.lastIndexOf('.') + 1
        );

        int documentSize = benchmark
                .getAsJsonObject("params")
                .get("documentSize")
                .getAsInt();

        JsonObject metric =
                benchmark.getAsJsonObject("primaryMetric");

        double score = metric
                .get("score")
                .getAsDouble();

        JsonElement errorElement =
                metric.get("scoreError");

        double error = errorElement == null
                || errorElement.isJsonNull()
                ? Double.NaN
                : errorElement.getAsDouble();

        String unit = metric
                .get("scoreUnit")
                .getAsString();

        return new BenchmarkResult(
                benchmarkName,
                documentSize,
                score,
                error,
                unit
        );
    }
}
