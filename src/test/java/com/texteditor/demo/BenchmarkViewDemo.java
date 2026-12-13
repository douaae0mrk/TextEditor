
package com.texteditor.demo;

import com.texteditor.ui.BenchmarkView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;

public class BenchmarkViewDemo extends Application {

    @Override
    public void start(Stage stage) {

        BenchmarkView benchmarkView = new BenchmarkView();

        ScrollPane scrollPane = new ScrollPane(benchmarkView);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);

        Scene scene = new Scene(scrollPane, 1100, 850);

        stage.setTitle("Benchmark Visualization Demo");

        stage.setScene(scene);

        stage.setMinWidth(800);
        stage.setMinHeight(600);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
