package com.texteditor.spellchecker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class BKTreeTest {

    private BKTree tree;

    @BeforeEach
    void setUp() {
        tree = new BKTree();
    }

    private void populateTree() {
        tree.insert("cat");
        tree.insert("bat");
        tree.insert("rat");
        tree.insert("dog");
        tree.insert("cart");
        tree.insert("dogs");
    }

    @Test
    void testEmptyTree() {
        assertTrue(tree.search("cat", 1).isEmpty());
    }

    @Test
    void testInsertSingleWord() {
        tree.insert("cat");

        assertEquals(List.of("cat"), tree.search("cat", 0));
    }

    @Test
    void testInsertMultipleWords() {
        populateTree();

        List<String> results = tree.search("cat", 4);

        assertEquals(
                Set.of("cat", "bat", "rat", "dog", "cart", "dogs"),
                new HashSet<>(results)
        );

        assertEquals(6, results.size());
    }

    @Test
    void testDuplicateInsertion() {
        populateTree();

        tree.insert("cat");
        tree.insert("bat");
        tree.insert("rat");

        assertEquals(6, tree.search("cat", 4).size());
        assertEquals(List.of("cat"), tree.search("cat", 0));
        assertEquals(List.of("rat"), tree.search("rat", 0));
    }

    @Test
    void testExactMatch() {
        populateTree();

        assertEquals(List.of("dog"), tree.search("dog", 0));
        assertEquals(List.of("rat"), tree.search("rat", 0));
    }

    @Test
    void testSearchWithTolerance() {
        populateTree();

        List<String> results = tree.search("cat", 1);

        assertEquals(
                Set.of("cat", "bat", "rat", "cart"),
                new HashSet<>(results)
        );

        assertEquals(4, results.size());
    }

    @Test
    void testSearchMisspelledWord() {
        populateTree();

        assertEquals(List.of("cat"), tree.search("cot", 1));
    }

    @Test
    void testSearchWithDifferentWordLengths() {
        populateTree();

        assertEquals(
                Set.of("dog", "dogs"),
                new HashSet<>(tree.search("dog", 1))
        );
    }

    @Test
    void testNoMatch() {
        populateTree();

        assertTrue(tree.search("xyz", 1).isEmpty());
    }

    @Test
    void testInvalidInsertion() {
        IllegalArgumentException nullException =
                assertThrows(IllegalArgumentException.class,
                        () -> tree.insert(null));

        assertEquals(
                "Word cannot be null",
                nullException.getMessage()
        );

        IllegalArgumentException emptyException =
                assertThrows(IllegalArgumentException.class,
                        () -> tree.insert(""));

        assertEquals(
                "Word cannot be empty",
                emptyException.getMessage()
        );
    }

    @Test
    void testInvalidSearch() {
        IllegalArgumentException nullException =
                assertThrows(IllegalArgumentException.class,
                        () -> tree.search(null, 1));

        assertEquals(
                "Search word cannot be null",
                nullException.getMessage()
        );

        IllegalArgumentException emptyException =
                assertThrows(IllegalArgumentException.class,
                        () -> tree.search("", 1));

        assertEquals(
                "Search word cannot be empty",
                emptyException.getMessage()
        );

        IllegalArgumentException distanceException =
                assertThrows(IllegalArgumentException.class,
                        () -> tree.search("cat", -1));

        assertEquals(
                "Maximum distance cannot be negative",
                distanceException.getMessage()
        );
    }

    @Test
    void testCaseSensitivity() {
        tree.insert("Cat");
        tree.insert("cat");

        assertEquals(List.of("Cat"), tree.search("Cat", 0));
        assertEquals(List.of("cat"), tree.search("cat", 0));

        assertEquals(
                Set.of("Cat", "cat"),
                new HashSet<>(tree.search("cat", 1))
        );
    }

    @Test
    void testMaximumIntegerDistance() {
        populateTree();

        assertEquals(
                Set.of("cat", "bat", "rat", "dog", "cart", "dogs"),
                new HashSet<>(
                        tree.search("cat", Integer.MAX_VALUE)
                )
        );
    }

    @Test
    void testSearchAgainstBruteForce() {
        List<String> words = List.of(
                "cat", "bat", "rat", "dog", "cart",
                "dogs", "hello", "help", "world", "word"
        );

        for (String word : words) {
            tree.insert(word);
        }

        for (String query : words) {
            for (int tolerance = 0; tolerance <= 3; tolerance++) {

                Set<String> expected = new HashSet<>();

                for (String word : words) {
                    if (Levenshtein.distance(query, word)
                            <= tolerance) {
                        expected.add(word);
                    }
                }

                List<String> actual =
                        tree.search(query, tolerance);

                assertEquals(expected, new HashSet<>(actual));
                assertEquals(expected.size(), actual.size());
            }
        }
    }
}
