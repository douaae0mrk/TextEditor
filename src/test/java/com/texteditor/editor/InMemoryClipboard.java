package com.texteditor.editor;

import com.texteditor.editor.clipboard.ClipboardService;

import java.util.Optional;

public class InMemoryClipboard implements ClipboardService {

    private String text;
    private boolean writable = true;

    @Override
    public boolean writeText(String text) {
        if (!writable) {
            return false;
        }

        this.text = text;
        return true;
    }

    @Override
    public Optional<String> readText() {
        return Optional.ofNullable(text);
    }

    public void setWritable(boolean writable) {
        this.writable = writable;
    }

    public void clear() {
        text = null;
    }
}