/*
Author: Yigit Kokoglu

Lookup method 2: binary search on an alphabetically sorted array.
*/

public class BinarySearchLookup implements Lookup {

    /*
    in order binary search to work, the array we
    perform the lookup should be sorted.

    for this to not confuse it with other methods, in this
    specific lookup method i used sortedWords array instead of
    words.

    */
    private String[] sortedWords;
    private int[] freqs;
     
    BinarySearchLookup(String[] sortedWords, int[] freqs) {
        this.sortedWords = sortedWords;
        this.freqs = freqs;
    }

    /*
    find
    Parameters: word - lowercase word to search
    Returns: int - frequency of the word, 0 if not found
    Time complexity: O(log n), which occurs when we need to halve the lookup each time and we find it on the last step or dont find it at all.
    Best case is O(1), which is when our first calculated mid is a match.

    binary search uses 3 integers:
    low, mid and high. these use INDEXES rather than normal numbers, thats why we set
    high as sortedWords.length - 1, i also initialized the mid variable inside the method body
    rather than the loop just because, it will always update itself until we have a match.
    if we dont have a match, the low <= high condition will be false and the code returns 0
    which means we didnt find the word.

    Pseudocode:
    start with the whole array (low = first index, high = last index)
    while there are still words to check (low <= high)
    find the middle index, mid
    compare the given word with the word at mid
    if they are equal, return its frequency
    if the given word comes before, throw away mid and the right half
    if the given word comes after, throw away mid and the left half
    no words left to check, return 0
    
    */
    public int find(String word) {
        int low = 0;
        int high = sortedWords.length - 1;
        int mid;

        while(low <= high) {
            mid = (low + high) / 2;

             
            // compareTo compares two words alphabetically and returns a number:
            // c == 0 -> same word, we found it
            // c < 0  -> our word comes BEFORE the word at mid, go to the left half
            // c > 0  -> our word comes AFTER the word at mid, go to the right half
            // only the sign matters, not how big the number is

            int c = word.compareTo(sortedWords[mid]);

            if(c == 0) {
                return freqs[mid];
            } else if(c < 0) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return 0;
    }
}
