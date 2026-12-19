/*
Author: TODO

Stores (word, frequency) pairs. Collisions are solved with separate chaining.
Also used as a hash set to skip duplicate candidates.
*/
public class HashTable {
    private static final int M = 100003;

    /*
    hash
    Parameters: word - lowercase word
    Returns: int - bucket index between 0 and M - 1
    Time complexity: TODO

    Pseudocode:
    TODO
    */
    static int hash(String word) {
        // TODO
        return 0;
    }

    /*
    put
    Parameters: word - lowercase word, freq - its frequency
    Returns: nothing (adds the word or updates its frequency)
    Time complexity: TODO

    Pseudocode:
    TODO
    */
    void put(String word, int freq) {
        // TODO
    }

    /*
    get
    Parameters: word - lowercase word
    Returns: int - frequency of the word, 0 if not found
    Time complexity: TODO

    Pseudocode:
    TODO
    */
    int get(String word) {
        // TODO
        return 0;
    }

    /*
    contains
    Parameters: word - lowercase word
    Returns: boolean - true if the word is in the table
    Time complexity: TODO

    Pseudocode:
    TODO
    */
    boolean contains(String word) {
        // TODO
        return false;
    }

    /*
    size
    Parameters: none
    Returns: int - number of different words
    Time complexity: TODO

    Pseudocode:
    TODO
    */
    int size() {
        // TODO
        return 0;
    }

    /*
    keys
    Parameters: none
    Returns: String[] - all words, in no particular order
    Time complexity: TODO

    Pseudocode:
    TODO
    */
    String[] keys() {
        // TODO
        return new String[0];
    }

    /*
    loadFactor
    Parameters: none
    Returns: double - size / M
    Time complexity: TODO

    Pseudocode:
    TODO
    */
    double loadFactor() {
        // TODO
        return 0;
    }

    /*
    longestChain
    Parameters: none
    Returns: int - length of the longest chain
    Time complexity: TODO

    Pseudocode:
    TODO
    */
    int longestChain() {
        // TODO
        return 0;
    }
}
