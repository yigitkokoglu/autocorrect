/*
Author: Yagiz Tuylu

Connects everything: candidate generation, lookup and ranking.
GUI and Benchmark call this class.
*/
public class AutocorrectEngine {

    /*
    suggest
    Parameters: word - user input, k - number of suggestions, maxDist - 1 or 2, lookup - search method
    Returns: Candidate[] - best k suggestions from best to worst

    Pseudocode:
    Make the word lowercase
    Find the candidates
    Return the best k of them
    */
    static Candidate[] suggest(String word, int k, int maxDist, Lookup lookup) {

        // Words in the table are lowercase, so we make the input lowercase too
        // update (Hamza): changed toLowerCase() to (java.util.Locale.ENGLISH), reason is in TestSetReader
        String lower = word.toLowerCase(java.util.Locale.ENGLISH);

        Candidate[] candidates = CandidateGenerator.generate(lower, maxDist, lookup);

        return pickBest(candidates, k);
    }

    /*
    pickBest
    Parameters: candidates - words we found, k - number of suggestions
    Returns: Candidate[] - best k candidates from best to worst

    Pseudocode:
    Create a heap with size k
    Add all candidates to the heap
    Return the heap sorted
    */
    static Candidate[] pickBest(Candidate[] candidates, int k) {
        TopKHeap heap = new TopKHeap(k);

        for(int i = 0; i < candidates.length; i++) {
            heap.add(candidates[i]);
        }

        return heap.getSorted();
    }

    /*
    getSortedWords
    Parameters: table - words of big.txt
    Returns: String[] - all words in alphabetical order

    We need this array for linear and binary search

    Pseudocode:
    Get all entries from the table
    Copy the words to an array
    Sort the array and return it
    */
    static String[] getSortedWords(HashTable table) {
        HashTable.WordCount[] entries = table.getEntries();
        String[] words = new String[entries.length];

        for(int i = 0; i < entries.length; i++) {
            words[i] = entries[i].getKey();
        }

        MergeSort.sort(words);
        return words;
    }
}
