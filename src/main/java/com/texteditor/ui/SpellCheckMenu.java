
package com.texteditor.ui;

import com.texteditor.editor.Editor;
import com.texteditor.editor.EditorController;
import com.texteditor.spellchecker.SpellChecker;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SpellCheckMenu extends Menu {

    private static final int MAX_WORD_LENGTH = 64;

    private static final Pattern WORD =
            Pattern.compile("\\p{L}+(?:['’]\\p{L}+)*");

    private final Editor editor;
    private final EditorController controller;
    private final SpellChecker spellChecker;

    public SpellCheckMenu(
            Editor editor,
            EditorController controller,
            SpellChecker spellChecker) {

        super("Spelling");

        this.editor = editor;
        this.controller = controller;
        this.spellChecker = spellChecker;

        getItems().add(disabledItem("Select a word"));

        setOnShowing(event -> refresh());
    }

    private void refresh() {

        getItems().clear();

        WordRange range = findWord();

        if (range == null) {
            getItems().add(
                    disabledItem("Select a single word")
            );
            return;
        }

        String word = range.word();

        if (spellChecker.checkWord(word)) {
            getItems().add(
                    disabledItem("Correct spelling: " + word)
            );
            return;
        }

        getItems().add(
                disabledItem("Unknown word: " + word)
        );

        List<String> suggestions =
                spellChecker.suggestions(word);

        if (suggestions.isEmpty()) {
            getItems().add(
                    disabledItem("No suggestions available")
            );
        }

        for (String suggestion : suggestions) {

            MenuItem item = new MenuItem(suggestion);

            item.setOnAction(event -> {

                if (range.end() <= editor.getLength()
                        && editor.getTextRange(
                        range.start(), range.end()
                ).equals(word)) {

                    controller.handleReplace(
                            range.start(),
                            range.end(),
                            suggestion
                    );
                }
            });

            getItems().add(item);
        }

        getItems().add(new SeparatorMenuItem());

        MenuItem addWord =
                new MenuItem("Add to dictionary");

        addWord.setOnAction(
                event -> spellChecker.addWord(word)
        );

        getItems().add(addWord);
    }

    /**
     * Retrieves the selected word or the word
     * surrounding the cursor.
     */
    private WordRange findWord() {

        if (editor.hasSelection()) {

            int start = editor.getSelectionStart();
            int end = editor.getSelectionEnd();

            if (end - start > MAX_WORD_LENGTH) {
                return null;
            }

            String word = editor.getTextRange(start, end);

            return WORD.matcher(word).matches()
                    ? new WordRange(start, end, word)
                    : null;
        }

        int caret = editor.getCursorPosition();
        int length = editor.getLength();

        int left = Math.max(
                0, caret - MAX_WORD_LENGTH - 1
        );

        int right = caret + Math.min(
                length - caret, MAX_WORD_LENGTH + 1
        );

        Matcher matcher = WORD.matcher(
                editor.getTextRange(left, right)
        );

        while (matcher.find()) {

            int start = left + matcher.start();
            int end = left + matcher.end();

            if (start <= caret && caret <= end
                    && end - start <= MAX_WORD_LENGTH
                    && (start > left || left == 0)
                    && (end < right || right == length)) {

                return new WordRange(
                        start, end, matcher.group()
                );
            }
        }

        return null;
    }

    private MenuItem disabledItem(String text) {

        MenuItem item = new MenuItem(text);
        item.setDisable(true);

        return item;
    }

    private record WordRange(
            int start,
            int end,
            String word) {}
}
