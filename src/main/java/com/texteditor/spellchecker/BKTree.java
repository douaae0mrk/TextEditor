package com.texteditor.spellchecker ;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class BKTree {
    private static class Node {
        private final String word ;
        private final Map<Integer , Node > children ;
        private Node(String word){
            this.word = word ;
            this.children = new HashMap<>();
        }
    }
    private Node root ;
    public BKTree(){
        root  = null ;
    }
    public void insert(String word){
        if (word == null) {
            throw new IllegalArgumentException("Word cannot be null");
        }
        if (word.isEmpty()) {
            throw new IllegalArgumentException("Word cannot be empty");
        }
        if(root == null ){
            root= new Node(word);
            return ;
        }
        insertRecursive(root , word);
    }
    private void insertRecursive(Node node , String word){
        int distance = Levenshtein.distance(word , node.word);
        if (distance == 0 ){
            return ;
        }
        if(node.children.get(distance)!=null){
            insertRecursive(node.children.get(distance),word);
        }else{
            node.children.put(distance, new Node(word));
        }
    }
    public List<String> search(String word , int maxDistance){
        if (word == null) {
            throw new IllegalArgumentException("Search word cannot be null");
        }
        if (word.isEmpty()) {
            throw new IllegalArgumentException("Search word cannot be empty");
        }
        if (maxDistance < 0) {
            throw new IllegalArgumentException("Maximum distance cannot be negative");
        }
        List<String> results = new LinkedList<>();
        if(root== null){
            return  results ;
        }
        searchRecursive(root , word , maxDistance , results );
        return results ;
    }
    private void searchRecursive(Node node , String word , int maxDistance , List<String> results){
        int distance= Levenshtein.distance(word , node.word);
        if(distance <= maxDistance){
            results.add(node.word);
        }
        for (int i : node.children.keySet()){
            if (i<= (long) distance + maxDistance && i >= distance - maxDistance){
                searchRecursive(node.children.get(i), word , maxDistance , results );
            }
        }
    }

}