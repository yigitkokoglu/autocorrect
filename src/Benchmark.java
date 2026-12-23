import java.io.IOException;
import java.io.PrintWriter;

/*
Author: Yagiz Tuylu

Tests linear, binary and hash lookup, and compares heap with full sort.
Writes the results to results.csv.
*/
public class Benchmark {

    private static final int K = 5; // number of suggestions
    private static final int LINEAR_SAMPLE = 5; // linear is very slow in distance 2, so we test only 5 words
    private static final int ROUNDS = 200; // one ranking is too fast to measure, so we repeat it

    // This lookup doesn't search anything, it only counts
    private static class EmptyLookup implements Lookup {
        long calls = 0; // how many strings we generated

        public int find(String word) {
            calls++;
            return 0;
        }
    }

    /*
    main
    Parameters: args - not used
    Returns: nothing

    Pseudocode:
    Read big.txt and the test files
    Create the three lookup methods
    Test all of them with distance 1 and 2
    Compare heap and full sort
    Write the results to results.csv
    */

    public static void main(String[] args) throws IOException {

        long start = System.nanoTime();
        HashTable table = CorpusReader.load("data/big.txt");
        double loadTime = toMs(System.nanoTime() - start);

        start = System.nanoTime();
        String[] words = AutocorrectEngine.getSortedWords(table);
        int[] freqs = CorpusReader.getFrequencies(words, table);
        double sortTime = toMs(System.nanoTime() - start);

        Lookup linear = new LinearSearchLookup(words, freqs);
        Lookup binary = new BinarySearchLookup(words, freqs);
        Lookup hash = new HashTableLookup(table);

        String[] setNames = {"testset1", "testset2", "correct-words"};
        String[][][] sets = {
            TestSetReader.load("data/spell-testset1.txt"),
            TestSetReader.load("data/spell-testset2.txt"),
            TestSetReader.load("data/correct-words.txt")
        };

        warmUp(sets[0], linear, binary, hash);

        PrintWriter out = new PrintWriter("results.csv");

        writeTableInfo(out, table, freqs, loadTime, sortTime);

        write(out, "");
        write(out, "dataset,method,distance,words_tested,words_total,correct,accuracy_percent,"
                + "total_ms,avg_ms_per_word,estimated_total_ms,generation_ms,lookup_ms,ranking_ms,avg_strings_per_word");

        for(int dist = 1; dist <= 2; dist++) {
            for(int i = 0; i < sets.length; i++) {
                int linearCount = sets[i].length;
                if(dist == 2) {
                    linearCount = LINEAR_SAMPLE;
                }

                testMethod(out, setNames[i], sets[i], "linear", linear, dist, linearCount);
                testMethod(out, setNames[i], sets[i], "binary", binary, dist, sets[i].length);
                testMethod(out, setNames[i], sets[i], "hash", hash, dist, sets[i].length);
            }
        }

        write(out, "");
        compareHeapAndSort(out, sets[0], hash);

        out.close();
        System.out.println("Done, the results are in results.csv");
    }

    /*
    writeTableInfo
    Parameters: out - results.csv, table - words of big.txt, freqs - frequencies,
    loadTime - time of reading big.txt, sortTime - time of sorting the words
    Returns: nothing

    Pseudocode:
    Add all frequencies to find the total
    Write the information of the table
    */

    private static void writeTableInfo(PrintWriter out, HashTable table, int[] freqs, double loadTime, double sortTime) {
        long total = 0;
        for(int i = 0; i < freqs.length; i++) {
            total = total + freqs[i];
        }

        write(out, "info,value");
        write(out, "different_words," + table.size());
        write(out, "total_words," + total);
        write(out, "load_factor," + format(table.getLoadFactor()));
        write(out, "longest_chain," + table.getLongestChainLength());
        write(out, "build_hash_table_ms," + format(loadTime));
        write(out, "build_sorted_arrays_ms," + format(sortTime));
    }

    /*
    warmUp
    Parameters: rows - test words, linear, binary, hash - lookup methods
    Returns: nothing

    Java is slow at the start, so we run some words before we measure.

    Pseudocode:
    Run the first 50 words, dont save the time
    */

    private static void warmUp(String[][] rows, Lookup linear, Lookup binary, Lookup hash) {
        for(int i = 0; i < 50 && i < rows.length; i++) {
            AutocorrectEngine.suggest(rows[i][0], K, 1, linear);
            AutocorrectEngine.suggest(rows[i][0], K, 2, binary);
            AutocorrectEngine.suggest(rows[i][0], K, 2, hash);
            CandidateGenerator.generate(rows[i][0], 2, new EmptyLookup());

            Candidate[] candidates = CandidateGenerator.generate(rows[i][0], 2, hash);
            for(int round = 0; round < ROUNDS; round++) {
                AutocorrectEngine.pickBest(candidates, K);
                sortAndTakeFirst(candidates, K);
            }
        }
    }

    /*
    testMethod
    Parameters: out - results.csv, setName - name of the test file, rows - {wrong, correct} words,
    methodName - name of the method, lookup - search method, maxDist - 1 or 2, count - how many words we test
    Returns: nothing

    Tests one method and writes one line to results.csv.

    We run generate two times:
    First with EmptyLookup, this is only the generating time
    Then with the real lookup, this is generating + lookup time
    The difference is the lookup time

    Pseudocode:
    For each word, run generate two times and measure them
    Pick the best k and measure it
    If the first suggestion is correct, correct++
    Calculate the total and the average time
    Write the line
    */

    private static void testMethod(PrintWriter out, String setName, String[][] rows, String methodName,
                                   Lookup lookup, int maxDist, int count) {
        EmptyLookup empty = new EmptyLookup();
        long generationTime = 0;
        long generationAndLookupTime = 0;
        long rankingTime = 0;
        int correct = 0;

        // Take the words from different parts of the file
        // 270 rows, count = 5: step = 54, rows 0, 54, 108, 162, 216
        int step = rows.length / count;

        for(int i = 0; i < count; i++) {
            String wrongWord = rows[i * step][0];
            String correctWord = rows[i * step][1];

            long time1 = System.nanoTime();
            CandidateGenerator.generate(wrongWord, maxDist, empty);
            long time2 = System.nanoTime();
            Candidate[] candidates = CandidateGenerator.generate(wrongWord, maxDist, lookup);
            long time3 = System.nanoTime();
            Candidate[] best = AutocorrectEngine.pickBest(candidates, K);
            long time4 = System.nanoTime();

            generationTime += time2 - time1;
            generationAndLookupTime += time3 - time2;
            rankingTime += time4 - time3;

            if(best.length > 0 && best[0].word.equals(correctWord)) {
                correct++;
            }
        }

        // We dont add the EmptyLookup time, it is only for measuring
        double totalMs = toMs(generationAndLookupTime + rankingTime);
        double averageMs = totalMs / count;
        double estimatedMs = averageMs * rows.length; // guess for all words
        double lookupMs = toMs(generationAndLookupTime - generationTime);

        // 5 words are not enough for accuracy, so we leave it empty
        String accuracy = "";
        if(count == rows.length) {
            accuracy = format(100.0 * correct / count);
        }

        // Same order as the first line in main
        String line = setName + "," + methodName + "," + maxDist;
        line = line + "," + count + "," + rows.length;
        line = line + "," + correct + "," + accuracy;
        line = line + "," + format(totalMs) + "," + format(averageMs) + "," + format(estimatedMs);
        line = line + "," + format(toMs(generationTime)) + "," + format(lookupMs) + "," + format(toMs(rankingTime));
        line = line + "," + empty.calls / count;
        write(out, line);
    }

    /*
    compareHeapAndSort
    Parameters: out - results.csv, rows - test words, lookup - search method
    Returns: nothing

    Pseudocode:
    Find the candidates of all words
    For each k, measure the heap and the full sort
    Write the average times
    */

    private static void compareHeapAndSort(PrintWriter out, String[][] rows, Lookup lookup) {
        Candidate[][] all = new Candidate[rows.length][];
        long totalCandidates = 0;
        for(int i = 0; i < rows.length; i++) {
            all[i] = CandidateGenerator.generate(rows[i][0], 2, lookup);
            totalCandidates += all[i].length;
        }

        write(out, "k,avg_candidates_per_word,heap_ns_per_word,full_sort_ns_per_word");

        int[] kValues = {1, 5, 10, 50, 100};

        for(int t = 0; t < kValues.length; t++) {
            int k = kValues[t];
            long heapTime = 0;
            long sortTime = 0;

            for(int round = 0; round < ROUNDS; round++) {
                for(int i = 0; i < all.length; i++) {
                    long time1 = System.nanoTime();
                    AutocorrectEngine.pickBest(all[i], k);
                    long time2 = System.nanoTime();
                    sortAndTakeFirst(all[i], k);
                    long time3 = System.nanoTime();

                    heapTime += time2 - time1;
                    sortTime += time3 - time2;
                }
            }

            int runs = ROUNDS * all.length;
            write(out, k + "," + totalCandidates / all.length + "," + heapTime / runs + "," + sortTime / runs);
        }
    }

    /*
    sortAndTakeFirst
    Parameters: candidates - words we found, k - number of suggestions
    Returns: Candidate[] - best k candidates from best to worst

    Pseudocode:
    Copy the array
    Sort the copy
    Return the first k of it
    */
    private static Candidate[] sortAndTakeFirst(Candidate[] candidates, int k) {
        Candidate[] copy = new Candidate[candidates.length];
        for(int i = 0; i < candidates.length; i++) {
            copy[i] = candidates[i];
        }

        MergeSort.sort(copy);

        int size = k;
        if(copy.length < k) {
            size = copy.length;
        }

        Candidate[] result = new Candidate[size];
        for(int i = 0; i < size; i++) {
            result[i] = copy[i];
        }
        return result;
    }

    /*
    write
    Parameters: out - results.csv, line - text to write
    Returns: nothing

    Writes the line to the file and to the terminal.
    */
    private static void write(PrintWriter out, String line) {
        out.println(line);
        System.out.println(line);
    }

    /*
    toMs
    Parameters: nanoseconds - time in nanoseconds
    Returns: double - time in milliseconds
    */
    private static double toMs(long nanoseconds) {
        return nanoseconds / 1000000.0;
    }

    /*
    format
    Parameters: number - any number
    Returns: String - number with 2 digits after the dot
    */
    private static String format(double number) {
        return String.format(java.util.Locale.ENGLISH, "%.2f", number); // update (Hamza): added java.util.Locale.ENGLISH because my turkish computer writes 0,29 and the csv file breaks with the comma
    }
}
