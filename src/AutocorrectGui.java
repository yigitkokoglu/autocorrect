import java.awt.*;
import javax.swing.*;


/*
Author: Yigit Kokoglu

Class for the GUI part of the autocorrect app, in the current state
it will be only a drawing of a window, the searchup engine doesnt
exist yet.

Somethings to lookout for code review, by default swing doesnt make
the windows (JFrame) visible, the person who is maintaining 
should call setVisible(true) to make it visible afterwards.

TODO:

Create the search engine
? Create the definitions box for the gui
Add a key listen to enter so you dont have to press search button (both will coexist)

*/
public class AutocorrectGui {

    /*
    main
    Draws the window for the methods with an input box,
    a corresponding button to the input box and sample results.

    Parameters: args - not used
    Returns: nothing
    */
   
    public static void main(String[] args) {

        Font font = new Font("Tahoma", Font.PLAIN, 14);
        Font bold = new Font("Tahoma", Font.BOLD, 14);
        
        // setting the font for: 
        UIManager.put("Label.font", font); // result texts
        UIManager.put("TextField.font", font); // input box font
        UIManager.put("Button.font", bold); // button font
        UIManager.put("RadioButton.font", bold); // lookup method options for binary, linear and hash


        JFrame frame = new JFrame("COMP201 Autocorrect");
        frame.setLayout(new GridLayout(0, 1)); // gridlayout sets the layout for the window, and its in row, column form, 0 rows mean infinite rows

        // method selection buttons
        JRadioButton linear = new JRadioButton("Linear Search", true); // the true parameter makes it so that this option is on by default.
        JRadioButton binary = new JRadioButton("Binary Search");
        JRadioButton hash = new JRadioButton("Hash Search");
        
        ButtonGroup group = new ButtonGroup(); // we make it a group so that the other ones select false automatically when we select something (aka set it as true)
        group.add(linear);
        group.add(binary);
        group.add(hash);

        JPanel methods = new JPanel(); // box that keeps the three options side by side
        methods.add(linear);
        methods.add(binary);
        methods.add(hash);
        frame.add(methods);

        // drawing input box and the button 
        JTextField inputField = new JTextField("speling", 20); // the "20" parameter here makes it so the text field (input box) is 20 letters wide
        JButton searchButton = new JButton("Search"); // the search button next to the input field. since there is no engine currently this doesnt do anything.

        JPanel search = new JPanel(); // box that keeps the input and the button side by side (just like we did in the methods panel)
        search.add(inputField);
        search.add(searchButton);
        frame.add(search);

        // result texts, sample text until the engine is ready
        // all of them are placeholders !!!!!!!!!!!!

        frame.add(new JLabel("  Did you mean: SPELLING"));
        frame.add(new JLabel("  Definition: ..."));
        frame.add(new JLabel("  Other suggestions: ..."));
        frame.add(new JLabel("  Execution time: ..."));

        frame.setSize(600, 320);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // closing the window stops the program
        frame.setVisible(true);






    }
}