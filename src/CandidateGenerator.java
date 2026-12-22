/*
Author: Yagiz Tuylu

Finds all real words that are close to the given word.
First it checks the word itself, then distance 1, then distance 2.
*/

public class CandidateGenerator {

    /*
    generate
    Parameters: word - lowercase input, maxDist - 1 or 2, lookup - search method
    Returns: Candidate[] - known words only, empty array if there are none
    Time complexity: O(C * L), C = how many strings we generate, L = time of one lookup
    L is O(n) for linear, O(log n) for binary, O(1) for hash (n = number of words in big.txt)

    Pseudocode:
    add the word to the queue
    while the queue is not empty, take the first one
    if it is a real word, add it to found
    if its distance is smaller than maxDist, generate its edits
    add the new ones to the queue with distance + 1
    copy found to an array and return it
    */

    static Candidate[] generate(String word, int maxDist, Lookup lookup) {

        HashTable seen = new HashTable(); // strings we already saw, so we dont check them again
        WordQueue queue = new WordQueue(); // strings waiting to be checked
        WordQueue found = new WordQueue(); // real words we found
        int foundCount = 0; // WordQueue has no size, so we count it here

        // Start with the word itself, its distance is 0
        seen.add(word);
        queue.enqueue(new Candidate(word, 0, lookup.find(word)));

        while(!queue.isEmpty()) {
            Candidate current = queue.dequeue();

            if(current.frequency > 0) { // 0 means it isnt in big.txt
                found.enqueue(current);
                foundCount++;
            }

            if(current.distance < maxDist) { // stop at maxDist
                String[] edits = EditOperations.generateAll(current.word);

                for(int i = 0; i < edits.length; i++) {
                    if(seen.add(edits[i])) { // true if we didnt see it before
                        int frequency = lookup.find(edits[i]);
                        queue.enqueue(new Candidate(edits[i], current.distance + 1, frequency));
                    }
                }
            }
        }

        // We know the count now, so we can create the array
        Candidate[] result = new Candidate[foundCount];
        for(int i = 0; i < foundCount; i++) {
            result[i] = found.dequeue();
        }
        return result;
    }
}
