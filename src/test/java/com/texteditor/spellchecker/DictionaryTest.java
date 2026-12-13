package com.texteditor.spellchecker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DictionaryTest {

    private Dictionary dictionary;

    @BeforeEach
    void setUp() {
        dictionary = new Dictionary();
    }

    @Test
    void testEmptyDictionary() {
        assertEquals(0, dictionary.size());
        assertTrue(dictionary.getWords().isEmpty());
        assertFalse(dictionary.contains("hello"));
    }

    @Test
    void testAddWord() {
        dictionary.addWord("hello");

        assertTrue(dictionary.contains("hello"));
        assertEquals(1, dictionary.size());
    }

    @Test
    void testMultipleWords() {
        dictionary.addWord("hello");
        dictionary.addWord("world");
        dictionary.addWord("java");

        assertEquals(3, dictionary.size());

        assertEquals(
                Set.of("hello", "world", "java"),
                dictionary.getWords()
        );
    }

    @Test
    void testDuplicateWords() {
        dictionary.addWord("hello");
        dictionary.addWord("hello");
        dictionary.addWord("HELLO");
        dictionary.addWord("  Hello  ");

        assertEquals(1, dictionary.size());
    }

    @Test
    void testCaseNormalization() {
        dictionary.addWord("HELLO");

        assertTrue(dictionary.contains("hello"));
        assertTrue(dictionary.contains("Hello"));
        assertTrue(dictionary.contains("HELLO"));

        assertEquals(
                Set.of("hello"),
                dictionary.getWords()
        );
    }

    @Test
    void testWhitespaceNormalization() {
        dictionary.addWord("  Java  ");

        assertTrue(dictionary.contains("java"));
        assertTrue(dictionary.contains("  JAVA  "));
        assertTrue(dictionary.contains("\tjava\n"));

        assertEquals(
                Set.of("java"),
                dictionary.getWords()
        );
    }

    @Test
    void testUnknownWord() {
        dictionary.addWord("hello");

        assertFalse(dictionary.contains("helo"));
        assertFalse(dictionary.contains("world"));
    }

    @Test
    void testContainsInvalidWords() {
        assertFalse(dictionary.contains(null));
        assertFalse(dictionary.contains(""));
        assertFalse(dictionary.contains("   "));
        assertFalse(dictionary.contains("\t\n"));
    }

    @Test
    void testAddNullWord() {
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> dictionary.addWord(null)
                );

        assertEquals(
                "Word cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void testAddEmptyOrBlankWord() {
        for (String word : new String[]{"", "   ", "\t\n"}) {

            IllegalArgumentException exception =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> dictionary.addWord(word)
                    );

            assertEquals(
                    "Word cannot be empty or blank",
                    exception.getMessage()
            );
        }

        assertEquals(0, dictionary.size());
    }

    @Test
    void testSpecialCharacters() {
        dictionary.addWord("Don't");
        dictionary.addWord("well-known");
        dictionary.addWord("CAFÉ");

        assertTrue(dictionary.contains("don't"));
        assertTrue(dictionary.contains("well-known"));
        assertTrue(dictionary.contains("café"));

        assertEquals(3, dictionary.size());
    }

    @Test
    void testUnmodifiableWords() {
        dictionary.addWord("hello");

        Set<String> words = dictionary.getWords();

        assertThrows(
                UnsupportedOperationException.class,
                () -> words.add("java")
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> words.remove("hello")
        );

        assertThrows(
                UnsupportedOperationException.class,
                words::clear
        );

        assertEquals(1, dictionary.size());
        assertTrue(dictionary.contains("hello"));
    }

    @Test
    void testIndependentSnapshot() {
        dictionary.addWord("hello");

        Set<String> snapshot = dictionary.getWords();

        dictionary.addWord("world");

        assertEquals(Set.of("hello"), snapshot);
        assertEquals(2, dictionary.size());
    }

    @Test
    void testLoadFromFile() throws IOException {
        dictionary.loadFromFile("/dictionary/test-words.txt");

        assertEquals(
                Set.of("hello", "world", "java",
                        "café", "don't", "well-known"),
                dictionary.getWords()
        );

        assertEquals(6, dictionary.size());
    }

    @Test
    void testLoadPreservesExistingWords() throws IOException {
        dictionary.addWord("computer");

        dictionary.loadFromFile("/dictionary/test-words.txt");

        assertTrue(dictionary.contains("computer"));
        assertTrue(dictionary.contains("hello"));
        assertEquals(7, dictionary.size());
    }

    @Test
    void testLoadSameFileTwice() throws IOException {
        dictionary.loadFromFile("/dictionary/test-words.txt");
        dictionary.loadFromFile("/dictionary/test-words.txt");

        assertEquals(6, dictionary.size());
    }

    @Test
    void testLoadEmptyFile() throws IOException {
        dictionary.loadFromFile("/dictionary/empty-words.txt");

        assertEquals(0, dictionary.size());
    }

    @Test
    void testMissingResource() {
        String path = "/dictionary/nonexistent.txt";

        IOException exception = assertThrows(
                IOException.class,
                () -> dictionary.loadFromFile(path)
        );

        assertEquals(
                "Dictionary resource not found: " + path,
                exception.getMessage()
        );
    }

    @Test
    void testInvalidResourcePath() {
        for (String path : new String[]{null, "", "   "}) {

            IllegalArgumentException exception =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> dictionary.loadFromFile(path)
                    );

            assertEquals(
                    "Dictionary resource path cannot be null or blank",
                    exception.getMessage()
            );
        }
    }
}
