package com.texteditor.editor;

import java.util.regex.Pattern;

public final class PlainText {

    private static final Pattern UNSUPPORTED =
            Pattern.compile("[\\x00-\\x08\\x0B-\\x1F\\x7F]");

    private PlainText() {}

    public static String normalize(String text) {
        text = text.replace("\r\n", "\n")
                .replace('\r', '\n');

        return UNSUPPORTED.matcher(text).replaceAll("");
    }
}