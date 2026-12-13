package com.texteditor.spellchecker ;
public class Levenshtein {
    public static  int distance  (String word1 , String word2){
        if (word1 == null || word2 == null) {
            throw new IllegalArgumentException("Input strings cannot be null");
        }
        int  m = word1.length() ;
        int n = word2.length();
        if (m==0 ) return n;
        if (n==0 ) return m ;
        int[][] d = new int[m+1][n+1];
        for(int i =0 ; i<=m; i++){
            d[i][0]= i ;
        }
        for(int j =0 ; j<=n; j++){
            d[0][j]= j ;
        }
        for(int i = 1 ; i<=m ; i++){
            for(int j =1 ; j<=n; j++){
                if(word1.charAt(i-1)==word2.charAt(j-1)){
                    d[i][j]=d[i-1][j-1] ;
                }else {
                    d[i][j]=1 + Math.min(d[i][j-1], Math.min( d[i-1][j],d[i-1][j-1]));
                }
            }
        }
        return d[m][n];
    }
}