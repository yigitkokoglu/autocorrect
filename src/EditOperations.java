/*
Author: Yigit Kokoglu

Generates all strings at edit distance 1 from a word:
deletions, transpositions, replacements and insertions.
*/

public class EditOperations {

    /*
    generateAll
    Parameters: word - lowercase word
    Returns: String[] - 54n + 25 strings, duplicates included

    Pseudocode:
    n = length of the word
    create the result array with size 54n + 25 (26 if the word is empty)
    add all deletions, transpositions, replacements and insertions to the array
    return the array
    */

    static String[] generateAll(String word) {
        int n = word.length();

        /*
        To explain why we do size = 54n + 25,

        a character deletion gives n strings,
        a character transposition (swapping two adjacent letters) gives n - 1 strings,
        a character replacement gives 26n strings, 26 letters for each position (n)
        a character insertion gives 26(n + 1) = 26n + 26 strings, 26 letters for each of the n + 1 gaps a string has

        to elaborate on the insertion bit:
        _d_o_g_ , dog has 3 letters, it has n + 1 = 4 gaps.

        so the total amount of strings add up to 54n + 25, which is the size of the
        array where we will return of all the possible strings.
        */
       
        int size = 54 * n + 25;
        if(n == 0) {
            size = 26; // if n is 0, the word is empty therefore we can only insert a letter, and we can do 26 of those insertions.
        }

        String[] result = new String[size]; // this will be the array for ALL possible strings.
        int k = 0; // next free index in result





        // 1) deletion, n strings will generate
        // add the part before the letter i to the part after it, making the letter i disappear.
        // word = "dog", when i = 0: "og", i = 1: "d" + "" + "g" = "dg", i = 2: "do" + "" = "do"

        for(int i = 0; i < n ; i++) {
            result[k] = word.substring(0, i) + word.substring(i + 1);
            k++;
        }




        // 2) transposition, n - 1 strings
        // swap the letter i with the letter after it (adjacent), last letter has no neighbour making it n - 1.
        // word = "dog", i = 0: "" + "o" + "d" + "g" = "odg", i = 1: "d" + "g" + "o" + "" = "dgo"

        for(int i = 0; i < n - 1; i++) {
            result[k] = word.substring(0, i) + word.charAt(i + 1) + word.charAt(i) + word.substring(i + 2);

            /*
            
            word.charAt(i + 1) + word.charAt(i)
            c a t
            0 1 2, i = 1:

            c t a
            
            */
           
            k++;
        }





        // 3) replacement, 26n strings
        // put every letter from a to z in the place of letter i
        // word = "dog", i = 0: "" + c + "og" = "aog", "bog", "cog", "dog", ....... ,"zog".

        for(int i = 0; i < n; i++) {
            for(char c = 'a'; c <= 'z'; c++) { // loop through all the letters from a -> z.
                result[k] = word.substring(0, i) + c + word.substring(i + 1);
                k++;
            }
        }





        // 4) insertion, 26(n + 1) strings
        // put every letter from a to z into GAP i, no letter is removed, see the gap explanation at the top (_d_o_g_).
        // word = "dog", i = 0: "" + c + "dog" = "adog", "bdog", ..., i = 3: "dog" + c + "" = "doga", ..., "dogs", ...

        for(int i = 0; i <= n; i++) { // loop condition is <= n because of the gap number being n + 1, i is the number of the GAP were in.
            for(char c = 'a'; c <= 'z'; c++) {
                result[k] = word.substring(0, i) + c + word.substring(i);
                k++;
            }
        }

        
        return result;
    }
}
 