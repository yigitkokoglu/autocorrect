import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/*
Author: Hamza Topalan
 
Reads a spelling test file.
Every line looks like this -> correct: wrong1 wrong2 ...
We turn each wrong word into one row -> {wrong, correct}
*/
public class TestSetReader {

/* splitBySpaces:
Parameters: text -> part of a line, for example " cata ct"
Returns: String[], words in the text without spaces 
Time complexity: O(n) -> n = text.length()
 */
    private static String[] splitBySpaces(String text){

        int numOfWords = 0;

        for(int i = 0; i < text.length(); i++){
            if(text.charAt(i) != ' ' && (i == 0 || text.charAt(i - 1) == ' ')){ // if this is not a space and there is a space before it or its the first character, new word is starting here
                numOfWords++;
            }
        }

        String[] words = new String[numOfWords];
        
        int index = 0; // empty place in the words array
        int start = -1; // start index of the current word, -1 because we are not inside the word

        for(int i = 0; i <= text.length(); i++){ // used <= because the last word may not have a space after it, so to not lose it, we used <=
            boolean isSpace = false; // lets say firstly it is a letter 

            if(i == text.length()){ // if the text is finished, we can treat the end like a space
                isSpace = true;
            }
            else if(text.charAt(i) == ' '){ // if this character is a space
                isSpace = true;
            }

            if(!isSpace && start == -1){ // if new word starts
                start = i;
            }
            else if(isSpace && start != -1){ // if current word ends
                words[index] = text.substring(start, i); // take the word and put it to words array
                index++;
                start = -1; // and we are not inside a word anymore
            }
        }
        return words;
    }


/* countRows:
Parameters: fileName -> test file that we want to read
Returns: int, total number of wrong words in the file 
Time complexity: O(n) -> n = number of characters in the file
 */
    private static int countRows(String fileName) throws IOException{
        
        int numOfRows  = 0; //number of wrong words

        BufferedReader reader = new BufferedReader(new FileReader(fileName)); //open the file
        String line = reader.readLine(); // read first line

        while(line != null){ // while the file still has lines
            int colon = line.indexOf(':'); // index of ':', -1 if there is no ':'
        
            if(colon != -1 && splitBySpaces(line.substring(0, colon)).length > 0){ // if there is : and there is a word on the left side(0, colon)
                numOfRows  += splitBySpaces(line.substring(colon + 1)).length; // add the number of wrong words on the right side
            } 
            
            line = reader.readLine(); // go to the next line
   
        }

        reader.close();
        return numOfRows ;
    }

/* load:
Parameters: fileName -> test file that we want to read
Returns: String[][], every row is (wrong, correct)
Time complexity: O(n) -> n = number of characters in the file
*/
    static String[][] load(String fileName) throws IOException{

        int numOfRows = countRows(fileName); // we need the size of the array before create it

        String[][] rows = new String[numOfRows][2]; // 2 columns because there will be only wrong and correct word

        int index = 0; // 

        BufferedReader reader = new BufferedReader(new FileReader(fileName)); // open the file again, now we are filling the array

        String line = reader.readLine(); // read first line

        while(line != null){ // while the file still has lines
            // update: changed toLowerCase() to (java.util.Locale.ENGLISH) because my computers language was turkish so I becomes ı and the words become wrong
            line = line.toLowerCase(java.util.Locale.ENGLISH); // normally Cat and cat is both true, but in java they are not equal. so to check if its written right, we make all letters lowercase
            int colon = line.indexOf(':'); // index of ':', -1 if there is no ':'

            if(colon != -1){ // if there is :
                String[] left = splitBySpaces(line.substring(0, colon)); // left side, correct word

                if(left.length > 0){ // if there is a word on the left side
                    String correct = left[0];
                    String[] wrongs = splitBySpaces(line.substring(colon + 1)); // right side, wrong words

                    for(int i = 0; i < wrongs.length; i++){ // one row for each wrong word
                        rows[index][0] = wrongs[i]; // first column, wrong word
                        rows[index][1] = correct; // second column, correct word
                        index++; 
                    }
                }

            }
        
            line = reader.readLine(); // go to the next line

        }

        reader.close();
        return rows;
    }
}
