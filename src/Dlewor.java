/**********************************************************************************************
 * @file : Dlewor.java
 * @description : A totally original word game that selects a five-letter word from a dictionary
 *                file and allows the user six turns to guess the target word. Color-coding the
 *                letters with grey (not in the target word), yellow (in the target word, but
 *                incorrectly placed), or green (in the target word and in the correct place)
 *                provides the user with "hints" in order to guess the word.
 * @author : Ella Shipman
 * @date : 6 February 2025
 *********************************************************************************************/

import java.util.*;
import java.io.*;

public class Dlewor {

    //Constants to allow colored text and backgrounds
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_WHITE = "\u001B[37m";

    public static final String ANSI_BLACK_BACKGROUND = "\u001B[40m";
    public static final String ANSI_GREEN_BACKGROUND = "\u001B[42m";
    public static final String ANSI_YELLOW_BACKGROUND = "\u001B[43m";
    public static final String ANSI_WHITE_BACKGROUND = "\u001B[47m";

    /*  --------------------------------------------------------------------------------------
     *   Main method
     */
    public static void main(String[] args) {
        //Print welcome message
        System.out.println("Welcome to Dlewor(TM)");

        //List of available words
        ArrayList<String> masterDictionary;
        masterDictionary = sortDictionary(args[0]);

        //Choosing the target word
        String winningWord = chooseWord(masterDictionary);

        //Setting up game
        int TURNS = 0;
        Scanner wordReader = new Scanner(System.in);
        String userWord = null;

        //While turns remain, prompt for user input
        while (TURNS < 7) {
            System.out.print("Enter word (" + TURNS + "): ");

            userWord = wordReader.nextLine();
            userWord = userWord.toLowerCase(Locale.ROOT);

            //If valid then print out with color-coding, if invalid prompt again
            if (linearSearch(userWord, 0, masterDictionary.size(), masterDictionary) > -1) {
                matchDlewor(userWord, winningWord);

                TURNS++;
            } else {
                System.out.println("Invalid word.");
            }
        }
        //Print losing message
        System.out.println("GAME OVER!");
        System.out.println("The correct word was \"" + winningWord + "\".");
    }
    //  --------------------------------------------------------------------------------------


    /*  --------------------------------------------------------------------------------------
     *   sortDictionary - sorts imported dictionary file and creates an ArrayList of all
     *                    words that are five letters in length. Returns the list of words.
     *   dictionary : the chosen dictionary file.
     */
    public static ArrayList<String> sortDictionary(String dictionary) {
        ArrayList<String> wordList = new ArrayList<>();
        FileInputStream currentDictionary = null;

        //Checking for null dictionary
        try {
            currentDictionary = new FileInputStream(dictionary);
        } catch (FileNotFoundException e) {
            System.out.println("Dictionary not found!");
            System.exit(1);
        }

        Scanner dictionaryReader = new Scanner(currentDictionary);

        //If word has five letters, add to list
        while (dictionaryReader.hasNextLine()) {
            String currentWord = dictionaryReader.nextLine();

            if (currentWord.length() == 5) {
                wordList.add(currentWord);
            }
        }

        //Return list
        return wordList;
    }
    //  --------------------------------------------------------------------------------------


    /*  --------------------------------------------------------------------------------------
     *   chooseWord - Generates a random number and selects the winning word out of the
     *                masterDictionary. Returns the selected word.
     *   dictionary : the sorted dictionary of five-letter words.
     */
    public static String chooseWord(ArrayList<String> dictionary) {
        Random randomGenerator = new Random();
        int randNum = randomGenerator.nextInt(dictionary.size());

        String chosenWord = null;
        try {
            chosenWord = dictionary.get(randNum);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Unable to select a target word.");
            System.exit(1);
        }

        return chosenWord;
    }
    //  --------------------------------------------------------------------------------------


    /*  --------------------------------------------------------------------------------------
     *   linearSearch - Linearly searches through an ArrayList of words to find a given
     *                  word. Returns the index of the target word in the dictionary, otherwise
     *                  returns -1.
     *   target : the word to be matched.
     *   start_index : the starting index for the dictionary.
     *   end_index : the ending index for the dictionary.
     *   dictionary : the sorted dictionary of five-letter words.
     */
    public static int linearSearch(String target, int start_index, int end_index, ArrayList<String> dictionary) {
        int wordIndex = -1;

        for (int i = start_index; i < end_index; i++) {
            if (dictionary.get(i).equals(target)) {
                wordIndex = i;
                break;
            }
        }

        return wordIndex;
    }
    //  --------------------------------------------------------------------------------------


    /*  --------------------------------------------------------------------------------------
     *   matchDlewor - Compares a user-inputted word to the winning word of the game. Prints
     *                  out the user's word with color-coded letters.
     *   goalWord : the word to be matched.
     *   userWord : the word inputted by the user
     */
    public static void matchDlewor(String userWord, String goalWord){
        int target_size = goalWord.length();

        //Separate each string into a char array
        char[] userLetters = new char[target_size];
        char[] goalLetters = new char[target_size];

        for (int i = 0; i < target_size; i++) {
            userLetters[i] = userWord.charAt(i);
            goalLetters[i] = goalWord.charAt(i);
        }

        //Tracking matches between userWord and goalWord
        int[] userMatch = new int[target_size];             //0 = no match, 1 = wrong spot, 2 = correct spot
        int[] goalMatch = new int[target_size];             //0 = no match, 1 = match

        //Check for correct letters in correct places
        for (int i = 0; i < target_size; i++) {
            if (goalLetters[i] == userLetters[i]) {
                userMatch[i] = 2;
                goalMatch[i] = 1;
            }
        }

        //Checking for a complete match
        if (foundMatch(userMatch)) {
            printDlewor(userWord, userMatch);
            System.out.println("CORRECT!");
            System.exit(0);
        }

        //Check for correct letters in incorrect places
        for (int i = 0; i < target_size; i++) {
            if (userMatch[i] == 0) {                                                    //Char in userWord is open
                for (int j = 0; j < target_size; j++) {
                    if ((userLetters[i] == goalLetters[j]) && (userMatch[j] == 0)) {    //Chars match and place in userWord is open
                        if (goalMatch[j] == 0) {                                        //Place in goalWord is open
                            userMatch[i] = 1;
                            goalMatch[j] = 1;
                            break;
                        }
                    }
                }
            }
        }

        //Print out words
        printDlewor(userWord, userMatch);
    }
    //  --------------------------------------------------------------------------------------

    /*  --------------------------------------------------------------------------------------
     *   foundMatch - Compares integers in an array to check if all elements are the same.
     *                Returns a boolean, true for match and false otherwise.
     *   charStatus : an integer array with the match status of each character in a word.
     */
    public static boolean foundMatch(int[] charStatus) {
        for (int i = 0; i < charStatus.length; i++) {
            if (charStatus[i] != 2) {                       //All chars must = 2 to match
                return false;
            }
        }

        return true;
    }
    //  --------------------------------------------------------------------------------------


    /*  --------------------------------------------------------------------------------------
     *   printDlewor - Prints out any String with color-coded [grey, yellow, green] chars
     *                 based on an integer value [0, 1, 2].
     *   givenStr : any string.
     *   charColor : an array detailing the match status of the given string.
     */
    public static void printDlewor(String givenStr, int[] charColor) {
        for (int i = 0; i < charColor.length; i++) {
            if (charColor[i] == 2) {
                System.out.print(ANSI_GREEN_BACKGROUND + ANSI_BLACK + "" + givenStr.charAt(i));
                System.out.print(ANSI_RESET);
            } else if (charColor[i] == 1) {
                System.out.print(ANSI_YELLOW_BACKGROUND + ANSI_BLACK + "" + givenStr.charAt(i));
                System.out.print(ANSI_RESET);
            } else {
                System.out.print(ANSI_WHITE_BACKGROUND + ANSI_BLACK + "" + givenStr.charAt(i));
                System.out.print(ANSI_RESET);
            }
        }
        System.out.println();
    }
    //  --------------------------------------------------------------------------------------

}
