package com.texteditor.spellchecker;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevenshteinTest {

    @Test
    void testInsertion() {
        assertEquals(1, Levenshtein.distance("cat", "cart"));
    }

    @Test
    void testDeletion() {
        assertEquals(1, Levenshtein.distance("cart", "cat"));
    }

    @Test
    void testSubstitution() {
        assertEquals(1, Levenshtein.distance("cat", "cut"));
    }

    @Test
    void testIdenticalWords() {
        assertEquals(0, Levenshtein.distance("cat", "cat"));
    }

    @Test
    void testMultipleOperations() {
        assertEquals(3, Levenshtein.distance("kitten", "sitting"));
    }

    @Test
    void testEmptyStrings() {
        assertEquals(0, Levenshtein.distance("", ""));
        assertEquals(3, Levenshtein.distance("", "cat"));
        assertEquals(3, Levenshtein.distance("cat", ""));
    }

    @Test
    void testNullInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> Levenshtein.distance(null, "cat"));

        assertThrows(IllegalArgumentException.class,
                () -> Levenshtein.distance("cat", null));
    }
}