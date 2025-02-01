/**********************************************************************************************
 * @file : Dlewor.java
 * @description : A totally original word game that selects a five-letter word from a dictionary
 *                file and allows the user six turns to guess the target word. Color-coding the
 *                letters with grey (not in the target word), yellow (in the target word, but
 *                incorrectly placed), or green (in the target word and in the correct place)
 *                provides the user with "hints" in order to guess the word.
 * @author : Ella Shipman
 * @date : 1 February, 2025
 *********************************************************************************************/

import java.util.*;
import java.io.*;

public class Dlewor {

    // constants to allow colored text and backgrounds
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_WHITE = "\u001B[37m";

    public static final String ANSI_BLACK_BACKGROUND = "\u001B[40m";
    public static final String ANSI_GREEN_BACKGROUND = "\u001B[42m";
    public static final String ANSI_YELLOW_BACKGROUND = "\u001B[43m";
    public static final String ANSI_WHITE_BACKGROUND = "\u001B[47m";

    public static void main(String[] args) {
        // print welcome message
        System.out.println("Welcome to Dlewor(TM)");

        // Hello World for colored text and background
        System.out.print(ANSI_GREEN_BACKGROUND + ANSI_BLACK + "Hello ");
        System.out.print(ANSI_YELLOW_BACKGROUND + ANSI_BLACK + "World");
        System.out.print(ANSI_WHITE_BACKGROUND + ANSI_BLACK + "!");
        System.out.println(ANSI_RESET);

        //Establishing list of five-letter words in container masterDictionary
        ArrayList<String> masterDictionary = new ArrayList<>();
        masterDictionary = sortDictionary(args[0]);
        System.out.println(masterDictionary);

        //Generating the word needed to win the game
        String winningWord = chooseWord(masterDictionary);
        System.out.println(winningWord);

        //Playing the game
        int TURNS = 0;
        Scanner wordReader = new Scanner(System.in);
        String userWord = null;

        //While turns remain, prompt for user input
        while (TURNS < 7) {
            System.out.print("Enter word (" + TURNS + "): ");                           //Prompt input

            userWord = wordReader.nextLine();
            userWord = userWord.toLowerCase(Locale.ROOT);

            if (linearSearch(userWord, masterDictionary) > -1) {                        //Check if word is valid
                matchDlewor(userWord, winningWord);                                     //Dlewor color-coding
            } else {                                                                    //Invalid, prompt again
                System.out.println("Invalid word.");
                TURNS--;
            }
            TURNS++;
        }
    }

    /*  --------------------------------------------------------------------------------------
     *   sortDictionary - sorts imported dictionary file and creates an ArrayList of all
     *                    words that are five letters in length. Returns the ArrayList.
     *   dictionary : the chosen dictionary with a list of words.
     */
    public static ArrayList<String> sortDictionary(String dictionary) {
        //Create container for all 5-letter words
        ArrayList<String> wordList = new ArrayList<>();

        //Opening file
        FileInputStream currentDictionary = null;
        try {
            currentDictionary = new FileInputStream(dictionary);
        } catch (FileNotFoundException e) {
            System.out.println("Dictionary not found!");
            System.exit(1);
        }

        //Creating scanner
        Scanner dictionaryReader = new Scanner(currentDictionary);

        //Sorting file------------------------------------------------------------------------
        while (dictionaryReader.hasNextLine()) {
            String currentWord = dictionaryReader.nextLine();          //Read word

            if (currentWord.length() == 5) {                           //Check length
                wordList.add(currentWord);                             //If 5, add to masterlist
            }
        }
        //------------------------------------------------------------------------------------

        //Return list
        return wordList;
    }
    //  --------------------------------------------------------------------------------------


    /*  --------------------------------------------------------------------------------------
     *   chooseWord - Generates a random number and selects the winning word out of the
     *                masterDictionary. Returns a string.
     *   dictionary : the sorted dictionary of five-letter words.
     */
    public static String chooseWord(ArrayList<String> dictionary) {
        //Generate random number
        Random randomGenerator = new Random();
        int randNum = randomGenerator.nextInt(dictionary.size() + 1);

        //Finding the selected word
        String chosenWord = null;
        try {
            chosenWord = dictionary.get(randNum);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Unable to generate a random word.");
            System.exit(1);
        }

        //Return the selected word
        return chosenWord;
    }
    //  --------------------------------------------------------------------------------------


    /*  --------------------------------------------------------------------------------------
     *   linearSearch - Linearly searches through an ArrayList of words to find a given
     *                  word. Returns the index of the target word in the dictionary, otherwise
     *                  returns -1.
     *   target : the word to be matched.
     *   dictionary : the sorted dictionary of five-letter words.
     */
    public static int linearSearch(String target, ArrayList<String> dictionary) {
        int wordStatus = -1;

        for (int i = 0; i < dictionary.size(); i++) {
            if (dictionary.get(i).equals(target)) {
                wordStatus = i;
                break;
            }
        }

        return wordStatus;
    }
    //  --------------------------------------------------------------------------------------


    /*  --------------------------------------------------------------------------------------
     *   matchDlewor - Compares a user-inputted word to the winning word of the game. Prints
     *                  out the user's word with color-coded letters.
     *   goalWord : the word to be matched.
     *   userWord : the word inputted by the user
     */
    public static void matchDlewor(String userWord, String goalWord){
        //0 = wrong letter, 1 = right letter in wrong spot, 2 = right letter in right spot
        int[] charStatus = new int[goalWord.length()];
        //First check: Correct letters in correct places
        //Create char arrays
        char[] userLetters = new char[userWord.length()];
        char[] goalLetters = new char[goalWord.length()];

        //Fill char arrays
        for (int i = 0; i < goalWord.length(); i++) {
            userLetters[i] = userWord.charAt(i);
            goalLetters[i] = goalWord.charAt(i);
        }
        //Compare char-to-char
        for (int i = 0; i < goalWord.length(); i++) {
            if (goalLetters[i] == userLetters[i]) {
                charStatus[i] = 2;
            }
        }

        //Checking for match
        if (foundMatch(charStatus)) {
            printDlewor(userWord, charStatus);
            System.out.println("CORRECT!");
            System.exit(0);
        }

        //Second check: Correct letters in incorrect places
        for (int i = 0; i < goalWord.length(); i++) {
            //If char in user word is not already matched
            if (charStatus[i] == 0) {
                //Comparing one char in user word to all letters in goal word
                for (int j = 0; j < goalWord.length(); j++) {
                    //If chars are matching AND the goal word's char is not already matching another char, change value
                    if ((userLetters[i] == goalLetters[j]) && (charStatus[j] == 0)) {
                        charStatus[i] = 1;
                        break;
                    }
                }
            }
        }

        //Print out words
        printDlewor(userWord, charStatus);
    }
    //  --------------------------------------------------------------------------------------

    /*  --------------------------------------------------------------------------------------
     *   foundMatch - Compares integers in an array to check if all elements are the same.
     *                Returns a boolean, true for match and false for no match.
     *   charStatus : an integer array with the match status of each character in a word.
     */
    public static boolean foundMatch(int[] charStatus) {

        //Checking each element in charStatus to see if it == 2 (indicating a match)
        for (int i = 0; i < charStatus.length; i++) {
            //Checks to see if target word is a match
            if (charStatus[i] != 2) {
                return false;                               //If not, return false
            }
        }

        return true;                                        //If so, return true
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
        System.out.println("");
    }
    //  --------------------------------------------------------------------------------------

}
