/*
    Author: Bilge

    Lookup method 3: dictionary lookup with our own hash table.

    Complexity (V = vocabulary size, M = buckets, a = V / M):
    build:  V insertions -> O(V) on average
    lookup: O(1 + a) on average, so checking C candidates costs O(C).
    (Linear search needs O(C * V), binary search O(C * log V).)
*/

public class HashTableLookup implements Lookup { //HashLookup class accessible from anywhere + implements Lookup interface and its methods.
    //it is the referance of table object
    private final HashTable table; // word -> frequency //just access in HashLookup class and it cannot be changed to point to another HashTable object
    
    /*
    HashLookup
    Parameters: table - word frequencies, built by CorpusReader.load
    Returns: - (constructor)
    Time complexity: O(1), the table is already built, we only keep a reference to it
    Time complexity: O(M), creates an empty bucket array of size M
    */

    public HashTableLookup(HashTable table) { //the HashTable object (table) - no new table/already created and filled table
        this.table = table;
    }

    //It takes a capacity value as input and creates a new, empty HashTable object of that size.
    public HashTableLookup(int capacity) { 
        this.table = new HashTable(capacity);
    }

    //Lookup interface method, we implemented it cause of that we use @Override.
    //Return value: int frequency
    @Override
    public int find(String word) {
        return table.get(word); //Searches for the given word using the 'get' method and returns the word's frequency.
    }
    
    /*
        It takes all the word and frequency information from a Hash Table (word frequencies)
        and copies it into the class's own internal table object.
        Return value: - (void)
    */
    public void build(HashTable wordFrequencies) {
        //Aliasing protection: if the same table reference is provided from outside, we exit immediately to avoid clearing it and deleting our own data.
        if (this.table == wordFrequencies) {
        return;
        }
        //First, we clear the contents of our table object so that the new words do not overwrite to old ones.
        table.clear();
        HashTable.WordCount[] entries = wordFrequencies.getEntries(); //We take all (word, frequency) pairs from the external table as a straight WordCount array.
        for (int i = 0; i < entries.length; i++) {
            table.put(entries[i].getKey(), entries[i].getNum()); //For each WordCount in the array, add its word and count to our table.
        }
    }


    // Inserts the word and its frequency into the table, or updates the frequency if the word already exists.
    // Return value: - (void function)
    public void insertNew(String word, int frequency) {
        table.put(word, frequency);
    }


    // Returns the frequency of the given word from the table, or 0 if the word is not found.
    // Return value: int - frequency of the word (0 if it is not present)
    public int getFrequency(String word) {
        return table.get(word);
    }

    
    // Checks whether the given word exists in the table.
    // Return value: boolean - true if the word is in the table, false if its not
    public boolean isThere(String word) {
        return table.isThere(word);
    }


    // Returns the display name of this lookup implementation.
    // Return value: String - "Hash-Based Lookup"
    public String getName() {
        return "Hash-Based Lookup";
    }


    // Returns the number of distinct words currently stored in the table (n).
    // Return value: int - number of unique keys
    public int size() {
        return table.size();
    }


    // Returns the total number of buckets in the table (M).
    // Return value: int - bucket array capacity
    public int getCapacity() {
        return table.getCapacity();
    }


    // Returns the load factor of the table (a = n / M).
    // Return value: double - load factor
    public double getLoadFactor() {
        return table.getLoadFactor();
    }


    // Returns the length of the longest linked-list chain in the table.
    // Return value: int - number of nodes in the most crowded bucket
    public int getLongestChainLength() {
        return table.getLongestChainLength();
    }
}
