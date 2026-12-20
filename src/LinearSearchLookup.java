/*
Author: Yigit Kokoglu

Lookup method 1: checks the array from the first word to the last.
*/

public class LinearSearchLookup implements Lookup {

    private String[] words;
    private int[] freqs;

    LinearSearchLookup(String[] words, int[] freqs) {
        this.words = words;
        this.freqs = freqs;
    }

    /*
    find
    Parameters: word - lowercase word to search
    Returns: int - frequency of the word, 0 if not found
    Time complexity: O(n) (This is the worst case where the match is in the last index of the array)
    Best case is O(1), which the match is the first index/word in the array.

    Pseudocode:
    checks all the words inside the array "words"
    using a for loop looping for words.length
    check if the given word "word" is equal to the
    word at words[i], if so, return freqs[i] which is 
    the amount of times the word appears in our dictionary (big.txt).
    (the code returns 0 to anything that isnt in big.txt including real words that arent in big.txt)

    if there is no equal found, returns 0 which basically means
    there ISNT any matches found, hence this word ISNT in big.txt.
    */

    public int find(String word) {
        for(int i = 0; i < words.length; i++) {
            if(word.equals(words[i])) {
                return freqs[i];
            }
        }
        return 0;
    }
}
