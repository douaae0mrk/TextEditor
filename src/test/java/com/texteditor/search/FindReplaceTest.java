
package com.texteditor.search;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FindReplaceTest {

    @Test
    void testFindFirstOccurrence() {
        assertEquals(0,
                new KMP("hello")
                        .indexOf("hello world", 0));
    }

    @Test
    void testFindFromPosition() {
        assertEquals(6,
                new KMP("hello")
                        .indexOf("hello hello", 1));
    }

    @Test
    void testRepeatedPrefix() {
        assertEquals(2,
                new KMP("aaab")
                        .indexOf("aaaaab", 0));
    }

    @Test
    void testMissingPattern() {
        assertEquals(-1,
                new KMP("java")
                        .indexOf("hello world", 0));
    }

    @Test
    void testEmptyDocument() {
        assertEquals(-1,
                new KMP("hello").indexOf("", 0));
    }

    @Test
    void testEmptyPattern() {
        assertThrows(IllegalArgumentException.class,
                () -> new KMP(""));
    }

    @Test
    void testWraparound() {
        assertEquals(0,
                FindReplace.findNext("hello world",
                        "hello", 11));
    }

    @Test
    void testCaseSensitiveSearch() {
        assertEquals(-1,
                new KMP("hello").indexOf("Hello", 0));
    }

    @Test
    void testReplaceAll() {

        FindReplace.Result result =
                FindReplace.replaceAll(
                        "hello hello", "hello", "hi"
                );

        assertEquals("hi hi", result.text());
        assertEquals(2, result.count());
    }

    @Test
    void testReplaceWithEmptyString() {

        FindReplace.Result result =
                FindReplace.replaceAll("abcabc", "abc", "");

        assertEquals("", result.text());
        assertEquals(2, result.count());
    }

    @Test
    void testNonOverlappingMatches() {

        FindReplace.Result result =
                FindReplace.replaceAll("aaaaa", "aa", "b");

        assertEquals("bba", result.text());
        assertEquals(2, result.count());
    }

    @Test
    void testReplacementContainsSearchPattern() {

        FindReplace.Result result =
                FindReplace.replaceAll("aaa", "a", "aa");

        assertEquals("aaaaaa", result.text());
        assertEquals(3, result.count());
    }

    @Test
    void testReplaceWithoutMatches() {

        FindReplace.Result result =
                FindReplace.replaceAll("hello", "java", "python");

        assertEquals("hello", result.text());
        assertEquals(0, result.count());
    }

    @Test
    void testLiteralSpecialCharacters() {

        FindReplace.Result result =
                FindReplace.replaceAll("a.b.c", ".", "-");

        assertEquals("a-b-c", result.text());
        assertEquals(2, result.count());
    }

    @Test
    void shouldCountMultipleOccurrences() {
        assertEquals(3,
                FindReplace.countOccurrences("java java java", "java"));
    }

    @Test
    void shouldReturnZeroWhenNoMatches() {
        assertEquals(0,
                FindReplace.countOccurrences("hello world", "java"));
    }

    @Test
    void shouldCountNonOverlappingOccurrences() {
        assertEquals(2,
                FindReplace.countOccurrences("AAAAA", "AA"));
    }

    @Test
    void shouldHandleEmptyQuery() {
        assertEquals(0,
                FindReplace.countOccurrences("hello", ""));
    }

    @Test
    void shouldBeCaseSensitive() {
        assertEquals(1,
                FindReplace.countOccurrences("Java java JAVA", "java"));
    }
}
