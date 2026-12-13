package com.texteditor.spellchecker ;

import java.io.*;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.nio.charset.StandardCharsets;

public class Dictionary {
    private final Set<String> words ;
    public Dictionary (){
        words= new HashSet<>();
    }
    public void addWord(String word){
        if (word == null) {
            throw new IllegalArgumentException("Word cannot be null");
        }

        if (word.isBlank()) {
            throw new IllegalArgumentException("Word cannot be empty or blank");
        }
        words.add(normalize(word));
    }
    public boolean contains (String word){
        if(word==null || word.isBlank() ){
            return false ;
        }
        word  =normalize(word);
        return words.contains(word);
    }
    public int size(){
        return words.size();
    }
    public Set<String> getWords(){
        return Set.copyOf(words);
    }
    private String normalize (String word ){
        return word.strip().toLowerCase(Locale.ROOT);
    }
    public void loadFromFile(String resourcePath) throws IOException {
        if(resourcePath==null || resourcePath.isBlank()){
            throw new IllegalArgumentException(
                    "Dictionary resource path cannot be null or blank"
            );        }
        InputStream file = Dictionary.class.getResourceAsStream(resourcePath);
        if(file == null){
            throw new IOException("Dictionary resource not found: "+ resourcePath);
        }
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(file, StandardCharsets.UTF_8))){
            String line ;
            while((line= reader.readLine())!= null){
                if(!line.isBlank()){
                    addWord(line);
                }
            }
        }
    }
}