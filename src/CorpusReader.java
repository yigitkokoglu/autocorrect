/*
Author: Bilge

Reads big.txt and counts how many times each word appears.
The text is lower-cased and split into words made of letters only.
Everything else (spaces, digits, punctuation, apostrophe (') shows the end of the word.
*/

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class CorpusReader {

    /*
    load method:
    Parameters: path - text file, e.g. data/big.txt
    Returns: HashTable - every word with its frequency
    Time complexity: O(C) on average, C = number of characters in the file
    (every word is counted with one hash table search, O(1 + a) on average)
    */
    static HashTable load(String path) throws IOException { //It throws an error if the file cannot be found or cannot be read.
        HashTable table = new HashTable(); //It creates an empty table where we will add the words.
        /*  
            FileReader reads the file character by character.
            BufferedReader reads a large chunk from it at once and keeps it in memory (buffer).
            Then readLine() reads the file line by line.
            Since we want to read line by line, we use the two together, one inside the other.

            For this we write:
            new BufferedReader(new FileReader(path))
            This means:
            First a FileReader is created, which reads the file character by character.
            Then it is passed to BufferedReader's constructor, so BufferedReader holds the FileReader inside it.
        */
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
              String line = reader.readLine(); //It reads the first line. When the file ends, readLine returns null.
        while (line != null) { //It keeps returning until the file is finished.
            /*
                It passes the single line read via reader.readLine() to the addWords method.
                The addWords method then extracts the words from this line and adds
                them to the table (HashTable), or increments their count by 1 if they already exist.
            */
            addWords(line, table);
            line = reader.readLine(); //It reads the next line and writes it into the line variable. 
                                    //Then, the loop returns to the beginning.
        }
        return table;
        /*
          Normally, we added reader.close() here however, if an error occurs while reading the file,
          the code might terminate before reaching the end, leaving the reader open.
          For this reason, we use the "try-with-resources" structure, which ensures
          that the reader is automatically closed once its task is complete regardless of whether an error occurs or not.

          Note: The original version of the code included "reader.close()", but VS Code suggested this alternative approach.
          Then, I looked into it, and since it made sense to me, I decided to implement it.  
        */
        }
    }

    /*
    addWords method:
        Purpose of addWorks: Scan a line of text from left to right in a single pass,
        extract the groups of characters (words), and store them in a hash table.
    Parameters: line - one line of the file, table - where the words are counted
    Returns: nothing (void)
    Time complexity: O(length of the line) on average

    start == -1 → I am currently outside of a word (skipping over spaces, commas, numbers, etc.).
    start != -1 → I am currently inside a word (where 'start' represents the index of the word's first character).
    */
    private static void addWords(String line, HashTable table) {
        // update (Hamza): changed toLowerCase() to (java.util.Locale.ENGLISH), reason is in TestSetReader
        line = line.toLowerCase(java.util.Locale.ENGLISH);
        int start = -1; // start index of the current word, -1 = not inside a word
        for (int i = 0; i < line.length(); i++) {
            //It takes a single character from the i-th position of the text (String)
            //named 'line' and places it into the variable named 'c'.
            char c = line.charAt(i);

            //check if the "Is the character (c) between a and z?"
            boolean isLetter;
            if (c >= 'a' && c <= 'z') {
                isLetter = true;
            } else {
                isLetter = false;
            }

            if (isLetter && start == -1) { //the word is starting
                start = i; // a word begins
            } else if (!isLetter && start != -1) { //already in the word
                table.increment(line.substring(start, i)); //all explanations about this line are below
                start = -1;
            /*
                It says like this:
                I was inside a word when something that wasn't a letter appeared
                (a space, a period, an apostrophe, etc.) — this signals that the word has ENDED.
                I take out that segment using `line.substring(start, i)`,
                increment its count by 1 via `table.increment(...)`,
                reset `start` to -1, and exit the current state.

                !!!!!ATTENTIONNNN
                substring(start, i):
                It takes the word that begins at 'start' and ends just before 'i' (excluding 'i').

                Immediately after a word is taked out using `substring`, `table.increment(...)` takes that word,
                processes it within the hash table, and effectively records: "I have encountered another instance of this word."
                `substring` executes: For example, the word "octopus" is extracted.
                `increment("octopus")` is called:
                If "octopus" is not yet in the table: It is added as a new entry, and its count is set to 1.
                If "octopus" is already in the table (suppose it had appeared 3 times previously):
                Its count is incremented by 1, bringing the total to 4.
            */
            }
        }
        if (start != -1) { //It was written to ensure that the word left at the end of a line wouldn't be missed: safety check.
            table.increment(line.substring(start)); // word at the end of the line
            /*
            For example: "Hi mom"
                Since there is no space or period following the word "mom"
                the else if (!isLetter && start != -1) condition inside the loop never executes.
                In other words, without this if statement, the word "mom" at the end of the line
                would simply vanish without ever being added to the table.
            */
        }
    }

    /*
    getFrequencies method:
    Parameters: words - words to look up, table - word frequencies
    Returns: int[] - result[i] is the frequency of words[i]
    Time complexity: O(n) on average, n = number of words

    getFrequencies retrieves the frequency of each word from a provided list (words)
    by looking up each one in a table, and returns these counts as a new array of
    integers (int[]), maintaining the original order.

    Used to build the freqs arrays of linear search and binary search
    (for example with the keys from table.getEntries(), or after sorting them).
    */
    static int[] getFrequencies(String[] words, HashTable table) {
        int[] result = new int[words.length]; //Creates an empty int array with the exact same length as the given sequence of elements.
        for (int i = 0; i < words.length; i++) {
            result[i] = table.get(words[i]);
            //It searches for the word at index i (words[i]) in the table (table.get(...))
            //and writes the resulting frequency value to the corresponding position in the result array (result[i]).
            //(If the word is not in the table, 0 is written.)
        }
        return result;
    }
}
