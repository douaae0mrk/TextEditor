package com.texteditor.spellchecker ;

import java.io.IOException;
import java.util.*;

public class SpellChecker {
    private final Dictionary dictionary ;
    private final BKTree bkTree ;
    private static final int DEFAULT_MAX_DISTANCE = 2;
    private static final int DEFAULT_MAX_SUGGESTIONS = 5;
    public SpellChecker(Dictionary dictionary ){
        if(dictionary==null){
            throw new IllegalArgumentException("Dictionary cannot be null");
        }
        this.dictionary=new Dictionary() ;
        bkTree= new BKTree();
        Set<String> words = dictionary.getWords();
        for(String word :words ){
            this.dictionary.addWord(word);
            bkTree.insert(word);
        }
    }
    public SpellChecker() throws IOException{
        this(loadDefaultDictionary());

    }
    public boolean checkWord(String word){
        return dictionary.contains(word);
    }
    public List<String> suggestions(String word, int maxDistance , int maxSuggestions){
        if(maxDistance< 0 ){
            throw new IllegalArgumentException("Maximum distance cannot be negative");
        }
        if(maxSuggestions<0){
            throw new IllegalArgumentException("Maximum suggestions cannot be negative");
        }
        if(word==null || word.isBlank() || maxDistance==0 || maxSuggestions== 0 ){
            return List.of();
        }
        final String normalized = normalize(word) ;
        if(dictionary.contains(normalized)){
            return List.of();
        }
        List<String> results = bkTree.search(normalized ,maxDistance );
        Map<String, Integer> cache = new HashMap<>();
        for(String result : results){
            cache.put(result , Levenshtein.distance(result , normalized )) ;
        }

        Comparator<String> byDistance = Comparator.comparingInt(cache::get);
        results.sort((byDistance).thenComparing(Comparator.naturalOrder()));
        return results.stream().limit(maxSuggestions).toList();
    }

    public List<String> suggestions(String word){
        return suggestions(word , DEFAULT_MAX_DISTANCE , DEFAULT_MAX_SUGGESTIONS);
    }
    private static Dictionary loadDefaultDictionary() throws IOException{
        Dictionary dictionary1=  new Dictionary();
        dictionary1.loadFromFile("/dictionary/words.txt");
        return dictionary1;
    }
    private String normalize (String word ){
        return word.strip().toLowerCase(Locale.ROOT);
    }
    public void addWord(String word ){
        if (!dictionary.contains(word)) {
            dictionary.addWord(word);
            bkTree.insert(normalize(word));
        }
    }
}