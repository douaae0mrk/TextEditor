
package com.texteditor.search;

public final class KMP {

    private final String pattern;
    private final int[] prefix;

    public KMP(String pattern) {

        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException(
                    "Search pattern must not be empty"
            );
        }

        this.pattern = pattern;
        this.prefix = new int[pattern.length()];

        for (int i = 1, j = 0; i < pattern.length(); i++) {

            while (j > 0
                    && pattern.charAt(i) != pattern.charAt(j)) {
                j = prefix[j - 1];
            }

            if (pattern.charAt(i) == pattern.charAt(j)) {
                j++;
            }

            prefix[i] = j;
        }
    }

    public int indexOf(String text, int fromIndex) {

        if (fromIndex < 0 || fromIndex > text.length()) {
            throw new IndexOutOfBoundsException(
                    "Invalid search position"
            );
        }

        for (int i = fromIndex, j = 0; i < text.length(); i++) {

            while (j > 0
                    && text.charAt(i) != pattern.charAt(j)) {
                j = prefix[j - 1];
            }

            if (text.charAt(i) == pattern.charAt(j)) {
                j++;
            }

            if (j == pattern.length()) {
                return i - j + 1;
            }
        }

        return -1;
    }
}
