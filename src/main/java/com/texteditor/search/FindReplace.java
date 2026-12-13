
package com.texteditor.search;

public final class FindReplace {

    private FindReplace() {}

    public static int findNext(
            String text,
            String query,
            int fromIndex) {

        KMP kmp = new KMP(query);

        int match = kmp.indexOf(text, fromIndex);

        return match >= 0
                ? match
                : kmp.indexOf(text, 0);
    }

    public static Result replaceAll(
            String text,
            String query,
            String replacement) {

        KMP kmp = new KMP(query);

        int match = kmp.indexOf(text, 0);

        if (match < 0) {
            return new Result(text, 0);
        }

        StringBuilder output = new StringBuilder();

        int position = 0;
        int count = 0;

        while (match >= 0) {

            output.append(text, position, match);
            output.append(replacement);

            position = match + query.length();

            count++;

            match = kmp.indexOf(text, position);
        }

        output.append(text, position, text.length());

        return new Result(output.toString(), count);
    }
    public static int countOccurrences(String text, String query) {
        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null");
        }

        if (query == null) {
            throw new IllegalArgumentException("Query cannot be null");
        }

        if (query.isEmpty()) {
            return 0;
        }

        KMP kmp = new KMP(query);

        int count = 0;
        int position = 0;

        while (true) {
            int match = kmp.indexOf(text, position);

            if (match < 0) {
                break;
            }

            count++;
            position = match + query.length();
        }

        return count;
    }

    public record Result(String text, int count) {}
}
