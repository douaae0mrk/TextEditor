package com.texteditor.editor;

/**
 * Listener notified after a successful document modification.
 */
@FunctionalInterface
public interface DocumentChangeListener {

    void onDocumentChanged();
}