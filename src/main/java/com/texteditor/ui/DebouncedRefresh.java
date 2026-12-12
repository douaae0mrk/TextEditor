package com.texteditor.ui;

import com.texteditor.editor.DocumentChangeListener;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Delays expensive UI refreshes until document
 * modifications have stopped for 250 milliseconds.
 *
 * Must be used on the JavaFX Application Thread.
 */
public class DebouncedRefresh implements DocumentChangeListener {

    private final PauseTransition timer;
    private final BooleanSupplier isVisible;

    public DebouncedRefresh(Runnable refresh,
                            BooleanSupplier isVisible) {

        Objects.requireNonNull(refresh);
        this.isVisible = Objects.requireNonNull(isVisible);

        timer = new PauseTransition(Duration.millis(250));

        timer.setOnFinished(event -> {
            if (this.isVisible.getAsBoolean()) {
                refresh.run();
            }
        });
    }

    @Override
    public void onDocumentChanged() {
        if (isVisible.getAsBoolean()) {
            timer.playFromStart();
        } else {
            timer.stop();
        }
    }

    public void cancel() {
        timer.stop();
    }
}