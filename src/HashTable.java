/*  Author: Elif Bilge Girgin

    Collisions are resolved with separate chaining: every bucket is a linked list.

    The same class is used for three jobs:
        1. counting word frequencies in big.txt  -> increment(word)
        2. checking if a candidate is a real word -> get(word) / isThere(word)
        3. the "Seen" set of candidate generation -> add(word)
 
    Hash function (from the handout):
        h(w) = (w0*31^(n-1) + w1*31^(n-2) + ... + w(n-1)) mod M
        computed with Horner's rule: h = (31*h + w_i) mod M.
        Example: hash("cat") = 98262 when M = 100003.

    Time complexity (n keys, M buckets, load factor a = n / M):
    put / get / isThere / increment / add: O(1 + a) on average,
    O(n) in the worst case (every key in the same bucket).
*/
//our own table for quickly storing and finding words and their counts.
public class HashTable {

    //Default number of buckets: a large prime
    public static final int DEFAULT_CAPACITY = 100003; //how many buckets the table has
    //the prime 100003 was chosen because taking mod with a prime spreads the words more evenly across the buckets
    //this makes it run faster (the instructor also recommended this)

    //One element of a chain.
    private static class Node {
    //a single link (node) in the chain. Words that fall into the same bucket are connected to each other through these nodes (linked list)
        String key; //the word itself
        int num; //the number for that word (e.g. how many times it appears in big.txt)
        Node next; //the next node in the linked list

        private Node(String key, int num, Node next) { //Constructor
            this.key = key;
            this.num = num;
            this.next = next;
        }
    }

    // A (key, num) pair, used to copy the table into other structures.
    public static class WordCount { //used to give out how many times a word appears
        private final String key; //the word -- cannot be accessed or changed from outside
        private final int num; //its count -- cannot be accessed or changed from outside

        public WordCount(String key, int num) { //Constructor
            this.key = key;
            this.num = num;
        }

        //getter methods
        public String getKey() {
            return key;
        }

        public int getNum() {
            return num;
        }
    }

    //buckets array - each element of the array is a bucket - each bucket can hold 0, 1 or more nodes
    //if two words have the same hash, they go into the same bucket. The entries in the same bucket (linked nodes) are stored as a linked list.
    private Node[] buckets; // head of the node chain for keys with hash value i
    private int capacity;   // M (100003) -- number of buckets
    private int size;       // number of different keys!!!

    public HashTable() { // parameterless constructor 
        this(DEFAULT_CAPACITY); //100003 buckets
    }

   //constructor with a parameter
    public HashTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive integer");
        }
        this.capacity = capacity;
        this.buckets = new Node[capacity];
        this.size = 0;
    }

    /*
        hash
        Parameters: key - the word
        Returns: int - the bucket index h, between 0 and M - 1
        Time complexity: O(L), L = length of the word

        Pseudocode:
        h = 0
        for each character c of key:
        h = (31 * h + c) mod M
        return h
    */
    /*
        Horner's rule:
        We take "mod M" at every step, so h is always smaller
        than M and 31 * h + char fits in a long without overflow.
    */
    //the part where we turn the word into a bucket number
    //Return value: integer h (bucket index )
    int hash(String key) {
        long h = 0;
        for (int i = 0; i < key.length(); i++) { //for each letter, multiply the previous result by 31 + add the letter's ASCII value and take the mod
            h = (31 * h + key.charAt(i)) % capacity; // 31 is bigger than the 26 letters of the alphabet + it is prime -- the instructor already gave it
        }
        return (int) h; //bucket number

        //Example:
        //"cat" (c=99,a=97,t=116)
        //c : h= 31.0 + 99 = 99
        //a : h=31.99 + 97 = 3166
        // t : h=31.3166 + 116 = 98262 (same result even after taking mod 100003)
        // goes to bucket[98262]
    }

    /*
        findNode
        Parameters: key - the word we are looking for
        Returns: Node - the node that holds key, or null if key is not in the table
        Time complexity: O(1 + a) on average, O(n) in the worst case

        Pseudocode:
        current = head of bucket hash(key)
        while current is not null:
        if current.key equals key, return current
        current = current.next
        return null
    */
    //Walks the chain of the key's bucket. Returns the node, or null if not found.
    //Return value: node
    private Node findNode(String key) { //function that finds the word in the table
        Node current = buckets[hash(key)];
        while (current != null) {
            if (current.key.equals(key)) {
                return current; //if the current node's key equals the key we are looking for, return it -- search ends
            }
            current = current.next; //otherwise move to the next node
        }
        return null; // if we reached null, just return null
    }

    //Adds a new node at the front of its chain (the key must not be in the table).
    //Return value: none - void function
    private void insertNew(String key, int num) { //no return value, so we make it a void function
        int index = hash(key);
        buckets[index] = new Node(key, num, buckets[index]);
        size++;
    }

    /*
        put
        Parameters: key - the word, num - the number to store for it
        Returns: nothing
        Time complexity: O(1 + a) on average, O(n) in the worst case

        Pseudocode:
        node = findNode(key)
        if node is not null, node.num = num
        otherwise add a new node (key, num) to the front of its bucket
    */
    //Inserts the pair, or changes the num if the key already exists.
    //Return value: none - void function
    public void put(String key, int num) {
        Node node = findNode(key); //check whether it is in the bucket array
        if (node != null) { 
            node.num = num; // if the node already exists, just replace its count with the new one
        } else {
            insertNew(key, num); //if there is no node, add a new node with this key and num
        }
    }

    // Returns the num of the key, or 0 if the key is not in the table.
    //getter method
    public int get(String key) {
        Node node = findNode(key);
        if (node == null) {
            return 0;
        }
        return node.num;
    }

    // Returns true if the key is in the table.
    //Return value: true if a node is found, false otherwise 
    public boolean isThere(String key) {
        return findNode(key) != null;
    }

    /*
        increment
        Parameters: key - the word that was read from the text
        Returns: nothing
        Time complexity: O(1 + a) on average for one word, O(n) in the worst case.
        Called once for every word of big.txt, so building the table is O(N)
        on average (N = total number of words in the file).

        Pseudocode:
        node = findNode(key)
        if node is not null, node.num = node.num + 1
        otherwise add a new node (key, 1) to the front of its bucket
    */
    // Word counting: adds 1 to the key's num, or inserts it with num 1.
    //Return value: none - void function
    public void increment(String key) { //word counting
        Node node = findNode(key); //if the word is in the table, increase its counter by 1
        if (node != null) {
            node.num++;
        } else {
            insertNew(key, 1); //otherwise we add it to the array and set that node's counter to 1 because we see it for the first time.
            //This way each word in the corpus is counted with a single table search, so it is O(1).
        }
    }

    /*
        add
        Parameters: key - the word to add to the "seen" set
        Returns: boolean - true if the word was new and it was added,
                 false if it was already there (a duplicate), nothing is added then
        Time complexity: O(1 + a) on average, O(n) in the worst case

        Pseudocode:
        if findNode(key) is not null, return false
        add a new node (key, 1) to the front of its bucket
        return true
    */
    /*
        Hash-set use:
            Adds the key if it is new.
            Returns true if it was added, false if it was already there (a duplicated).
        This needs only one search, instead of isThere() + put(). (make them together)
    */
    //the add method uses the table like a "seen set".
    //Return value:
    //if the word already exists, it returns false without adding anything (we found a duplicate word)
    //if the word does not exist, it adds the word and returns true.
    public boolean add(String key) {
        if (findNode(key) != null) {
            return false; //the word already exists
        }
        insertNew(key, 1); //if the word does not exist, add it, set its counter to 1 and return true
        return true;
    }

    //Number of different keys.
    public int size() {  //how many different words are in the table (n)
        return size;
    }

    // Number of buckets M.
    public int getCapacity() { // length of the array
        return capacity;
    }

    // Load factor = n / M
    public double getLoadFactor() {
        return (double) size / capacity;
    }

    // Length of the longest chain (asked in the report).
    //Return value: (int) number of nodes in the longest chain of the table - how many words are in the most crowded bucket
    public int getLongestChainLength() {
        int longest = 0;
        for (int i = 0; i < capacity; i++) {
            int length = 0; //must start from 0 for each bucket - that's why we declared it inside the for loop
            for (Node current = buckets[i]; current != null; current = current.next){
                length++;
            }
            if (length > longest) {
                longest = length;
            }
        }
        return longest;
    }

    /*
        getEntries
        Parameters: none
        Returns: WordCount[] - all (word, num) pairs, length n, in no particular order
        Time complexity: O(M + n) - every bucket is visited once, every node is copied once

        Pseudocode:
        entries = new WordCount array of length n, k = 0
        for each bucket i from 0 to M - 1:
        for each node in the chain of bucket i:
        entries[k] = (node.key, node.num)
        k = k + 1
        return entries
    */
    //Copies all pairs into an array (to build the linear / binary search arrays).
    //Return value: WordCount[] - a WordCount array containing all word + num pairs
    public WordCount[] getEntries() { //copies every word + num in the hash table together into a flat array.
        WordCount[] entries = new WordCount[size];
        int k = 0;
        for (int i = 0; i < capacity; i++) {
            Node current = buckets[i];
            while (current != null) {
                entries[k] = new WordCount(current.key, current.num);
                k++;
                current = current.next;
            }
        }
        return entries;
    }

    //Removes every key.
    //Return value: none - void
    public void clear() { //we call the clear method so that if the lookup is built twice in HashTableLookup, old words are not added on top of each other.
        for (int i = 0; i < capacity; i++) {
            buckets[i] = null;
        }
        size = 0;
    }
}