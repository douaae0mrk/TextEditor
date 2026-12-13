package com.texteditor.spellchecker;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpellCheckerTest {

    private Dictionary dictionary;
    private SpellChecker checker;

    @BeforeEach
    void setUp() {
        dictionary = new Dictionary();

        dictionary.addWord("cat");
        dictionary.addWord("cut");
        dictionary.addWord("bat");
        dictionary.addWord("rat");
        dictionary.addWord("dog");
        dictionary.addWord("car");
        dictionary.addWord("cart");
        dictionary.addWord("hello");
        dictionary.addWord("world");

        checker = new SpellChecker(dictionary);
    }

    @Test
    void testCorrectWords() {
        assertTrue(checker.checkWord("cat"));
        assertTrue(checker.checkWord("hello"));
        assertTrue(checker.checkWord("world"));
    }

    @Test
    void testIncorrectWords() {
        assertFalse(checker.checkWord("cot"));
        assertFalse(checker.checkWord("helo"));
        assertFalse(checker.checkWord("worl"));
    }

    @Test
    void testCheckWordNormalization() {
        assertTrue(checker.checkWord("CAT"));
        assertTrue(checker.checkWord("Hello"));
        assertTrue(checker.checkWord("  WORLD  "));
    }

    @Test
    void testCheckInvalidWords() {
        assertFalse(checker.checkWord(null));
        assertFalse(checker.checkWord(""));
        assertFalse(checker.checkWord("   "));
    }

    @Test
    void testNullDictionary() {
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> new SpellChecker(null)
                );

        assertEquals(
                "Dictionary cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void testEmptyDictionary() {
        SpellChecker emptyChecker =
                new SpellChecker(new Dictionary());

        assertFalse(emptyChecker.checkWord("cat"));
        assertTrue(emptyChecker.suggestions("cat").isEmpty());
    }

    @Test
    void testSuggestions() {
        assertEquals(
                List.of("hello"),
                checker.suggestions("helo", 1, 5)
        );
    }

    @Test
    void testSuggestionsRanking() {
        assertEquals(
                List.of("cat", "cut", "bat",
                        "car", "cart", "dog", "rat"),
                checker.suggestions("cot", 2, 10)
        );
    }

    @Test
    void testAlphabeticalTieBreaking() {
        assertEquals(
                List.of("cat", "cut"),
                checker.suggestions("cot", 1, 10)
        );
    }

    @Test
    void testMaximumSuggestions() {
        assertEquals(
                List.of("cat", "cut", "bat"),
                checker.suggestions("cot", 2, 3)
        );
    }

    @Test
    void testMaximumDistance() {
        assertEquals(
                List.of("cat", "cut"),
                checker.suggestions("cot", 1, 10)
        );
    }

    @Test
    void testDefaultSuggestions() {
        assertEquals(
                List.of("cat", "cut", "bat", "car", "cart"),
                checker.suggestions("cot")
        );

        assertEquals(
                checker.suggestions("cot", 2, 5),
                checker.suggestions("cot")
        );
    }

    @Test
    void testSuggestionNormalization() {
        assertEquals(
                checker.suggestions("cot"),
                checker.suggestions("  COT  ")
        );
    }

    @Test
    void testSuggestionsForCorrectWord() {
        assertTrue(checker.suggestions("cat").isEmpty());
        assertTrue(checker.suggestions("HELLO").isEmpty());
        assertTrue(checker.suggestions("  world  ").isEmpty());
    }

    @Test
    void testSuggestionsForInvalidWords() {
        assertTrue(checker.suggestions(null).isEmpty());
        assertTrue(checker.suggestions("").isEmpty());
        assertTrue(checker.suggestions("   ").isEmpty());
    }

    @Test
    void testNoSuggestions() {
        assertTrue(
                checker.suggestions("zzzzzz", 2, 5).isEmpty()
        );
    }

    @Test
    void testZeroMaximumDistance() {
        assertTrue(
                checker.suggestions("cot", 0, 5).isEmpty()
        );
    }

    @Test
    void testZeroMaximumSuggestions() {
        assertTrue(
                checker.suggestions("cot", 2, 0).isEmpty()
        );
    }

    @Test
    void testNegativeMaximumDistance() {
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> checker.suggestions("cot", -1, 5)
                );

        assertEquals(
                "Maximum distance cannot be negative",
                exception.getMessage()
        );
    }

    @Test
    void testNegativeMaximumSuggestions() {
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> checker.suggestions("cot", 2, -1)
                );

        assertEquals(
                "Maximum suggestions cannot be negative",
                exception.getMessage()
        );
    }

    @Test
    void testNumericValidationBeforeEarlyReturn() {
        assertThrows(
                IllegalArgumentException.class,
                () -> checker.suggestions(null, -1, 5)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> checker.suggestions("cat", 2, -1)
        );
    }

    @Test
    void testAddWord() {
        assertFalse(checker.checkWord("zebra"));

        checker.addWord("zebra");

        assertTrue(checker.checkWord("zebra"));
    }

    @Test
    void testAddWordNormalization() {
        checker.addWord("  ZEBRA  ");

        assertTrue(checker.checkWord("zebra"));
        assertTrue(checker.checkWord("Zebra"));

        assertEquals(
                List.of("zebra"),
                checker.suggestions("zebr", 1, 5)
        );
    }

    @Test
    void testDictionaryAndBKTreeSynchronization() {
        assertTrue(
                checker.suggestions("zebr", 1, 5).isEmpty()
        );

        checker.addWord("zebra");

        assertTrue(checker.checkWord("zebra"));

        assertEquals(
                List.of("zebra"),
                checker.suggestions("zebr", 1, 5)
        );
    }

    @Test
    void testDuplicateWord() {
        checker.addWord("zebra");
        checker.addWord("zebra");
        checker.addWord("ZEBRA");
        checker.addWord("  zebra  ");

        assertEquals(
                List.of("zebra"),
                checker.suggestions("zebr", 1, 5)
        );
    }

    @Test
    void testAddNullWord() {
        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> checker.addWord(null)
                );

        assertEquals(
                "Word cannot be null",
                exception.getMessage()
        );
    }

    @Test
    void testAddBlankWord() {
        for (String word : List.of("", "   ", "\t\n")) {
            IllegalArgumentException exception =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> checker.addWord(word)
                    );

            assertEquals(
                    "Word cannot be empty or blank",
                    exception.getMessage()
            );
        }
    }

    @Test
    void testDefensiveCopy() {
        dictionary.addWord("zebra");

        assertFalse(checker.checkWord("zebra"));

        assertTrue(
                checker.suggestions("zebr", 1, 5).isEmpty()
        );
    }

    @Test
    void testInternalDictionaryIndependence() {
        checker.addWord("zebra");

        assertTrue(checker.checkWord("zebra"));
        assertFalse(dictionary.contains("zebra"));
    }

    @Test
    void testDefaultConstructor() throws IOException {
        Dictionary expectedDictionary = new Dictionary();

        expectedDictionary.loadFromFile("/dictionary/words.txt");

        assertTrue(
                expectedDictionary.size() > 0,
                "The application dictionary must not be empty"
        );

        SpellChecker defaultChecker = new SpellChecker();

        for (String word : expectedDictionary.getWords()) {
            assertTrue(defaultChecker.checkWord(word));
        }
    }
}
