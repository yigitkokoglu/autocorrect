import java.awt.*;
import java.io.IOException;
import javax.swing.*;


/*
Author: Yigit Kokoglu (window), Yagiz Tuylu (connection to the engine)

Class for the GUI part of the autocorrect app. The user writes a word,
selects a lookup method and clicks search (or presses enter), and the
suggestions come from AutocorrectEngine.

Somethings to lookout for code review, by default swing doesnt make
the windows (JFrame) visible, the person who is maintaining 
should call setVisible(true) to make it visible afterwards.
*/


public class AutocorrectGui {

    private static final int K = 5; // number of suggestions
    private static final int MAX_DIST = 2; // maximum edit distance

    /*
    main
    Reads big.txt, creates the three lookup methods and draws the window.

    Parameters: args - not used
    Returns: nothing
    */
   
    public static void main(String[] args) throws IOException {

        // Read big.txt once at the start
        HashTable table = CorpusReader.load("data/big.txt");
        String[] words = AutocorrectEngine.getSortedWords(table);
        int[] freqs = CorpusReader.getFrequencies(words, table);

        // The three search methods, all of them use the same words
        Lookup linearLookup = new LinearSearchLookup(words, freqs);
        Lookup binaryLookup = new BinarySearchLookup(words, freqs);
        Lookup hashLookup = new HashTableLookup(table);

        Font font = new Font("Tahoma", Font.PLAIN, 14);
        Font bold = new Font("Tahoma", Font.BOLD, 14);
        
        // Setting the font for:
        UIManager.put("Label.font", font); // result texts
        UIManager.put("TextField.font", font); // input box font
        UIManager.put("Button.font", bold); // button font
        UIManager.put("RadioButton.font", bold); // lookup method options for binary, linear and hash


        JFrame frame = new JFrame("COMP201 Autocorrect");
        frame.setLayout(new GridLayout(0, 1)); // gridlayout sets the layout for the window, and its in row, column form, 0 rows mean infinite rows

        // Method selection buttons
        JRadioButton linear = new JRadioButton("Linear Search");
        JRadioButton binary = new JRadioButton("Binary Search");
        JRadioButton hash = new JRadioButton("Hash Search", true); // the true parameter makes it so that this option is on by default.
        
        ButtonGroup group = new ButtonGroup(); // we make it a group so that the other ones select false automatically when we select something (aka set it as true)
        group.add(linear);
        group.add(binary);
        group.add(hash);

        JPanel methods = new JPanel(); // box that keeps the three options side by side
        methods.add(linear);
        methods.add(binary);
        methods.add(hash);
        frame.add(methods);

        // Drawing input box and the button
        JTextField inputField = new JTextField("speling", 20); // the "20" parameter here makes it so the text field (input box) is 20 letters wide
        JButton searchButton = new JButton("Search"); // the search button next to the input field

        JPanel search = new JPanel(); // box that keeps the input and the button side by side (just like we did in the methods panel)
        search.add(inputField);
        search.add(searchButton);
        frame.add(search);

        // Result texts, they are empty until the first search
        JLabel bestLabel = new JLabel("  Did you mean: ");
        JLabel othersLabel = new JLabel("  Other suggestions: ");
        JLabel timeLabel = new JLabel("  Execution time: ");

        frame.add(bestLabel);
        frame.add(new JLabel("  Definition: ...")); // placeholder until Definitions is done
        frame.add(othersLabel);
        frame.add(timeLabel);

        // This part runs when we click the search button
        searchButton.addActionListener(event -> {
            String word = inputField.getText().trim(); // trim removes the spaces at the start and end

            if(word.isEmpty()) {
                bestLabel.setText("  Please write a word.");
                othersLabel.setText("  Other suggestions: ");
                timeLabel.setText("  Execution time: ");
                return;
            }

            Lookup lookup = hashLookup; // hash is the default
            if(linear.isSelected()) {
                lookup = linearLookup;
            } else if(binary.isSelected()) {
                lookup = binaryLookup;
            }

            // Measure the time of the search
            long start = System.nanoTime();
            Candidate[] suggestions = AutocorrectEngine.suggest(word, K, MAX_DIST, lookup);
            long end = System.nanoTime();

            showResults(suggestions, bestLabel, othersLabel);
            timeLabel.setText("  Execution time: " + (end - start) / 1000000.0 + " ms"); // nanoseconds to milliseconds
        });

        frame.getRootPane().setDefaultButton(searchButton); // enter key also clicks the search button

        frame.setSize(600, 320);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // closing the window stops the program
        frame.setVisible(true);
    }

    /*
    showResults
    Writes the suggestions to the window.

    Parameters: suggestions - words to show, bestLabel - text of the best one, othersLabel - text of the others
    Returns: nothing
    */
    private static void showResults(Candidate[] suggestions, JLabel bestLabel, JLabel othersLabel) {

        if(suggestions.length == 0) {
            bestLabel.setText("  No suggestions found.");
            othersLabel.setText("  Other suggestions: ");
            return;
        }

        if(suggestions[0].distance == 0) { // the word is already correct
            bestLabel.setText("  Correct word: " + suggestions[0].word.toUpperCase(java.util.Locale.ENGLISH)); // update (Hamza): changed toUpperCase() to (java.util.Locale.ENGLISH), reason is in TestSetReader
        } else {
            bestLabel.setText("  Did you mean: " + suggestions[0].word.toUpperCase(java.util.Locale.ENGLISH)); // update (Hamza): changed toUpperCase() to (java.util.Locale.ENGLISH), reason is in TestSetReader
        }

        String others = "";
        for(int i = 1; i < suggestions.length; i++) {
            if(i > 1) { // comma between the words
                others = others + ", ";
            }
            others = others + suggestions[i].word;
        }
        othersLabel.setText("  Other suggestions: " + others);
    }
}
