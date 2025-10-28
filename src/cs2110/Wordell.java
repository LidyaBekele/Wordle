package cs2110;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;

/**
 * A console-based implementation of the popular "Wordle" word game.
 */
public class Wordell {

    /**
     * Returns a random entry from the valid word list in "words.txt".
     */
    static String getRandomValidWord() throws IOException {
        String[] validWords = Files.readString(Path.of("words.txt")).split("\n");
        Random rand = new Random();
        return validWords[rand.nextInt(validWords.length)];
    }

    /**
     * Returns a String that outputs a green tile containing the given character `c` to the console,
     * followed by a trailing space. Requires that `c` is an uppercase letter.
     */
    static String greenTile(char c) {
        assert 'A' <= c && c <= 'Z'; // make sure the parameter is an uppercase letter
        return "\u001B[102m " + c + " \u001B[0m ";
    }

    /**
     * Returns a String that outputs a yellow tile containing the given character `c` to the
     * console, followed by a trailing space. Requires that `c` is an uppercase letter.
     */
    static String yellowTile(char c) {
        assert 'A' <= c && c <= 'Z'; // make sure the parameter is an uppercase letter
        return "\u001B[103m " + c + " \u001B[0m ";
    }

    /**
     * Returns a String that outputs a gray tile containing the given character `c` to the console,
     * followed by a trailing space. Requires that `c` is an uppercase letter.
     */
    static String grayTile(char c) {
        assert 'A' <= c && c <= 'Z'; // make sure the parameter is an uppercase letter
        return "\u001B[47m " + c + " \u001B[0m ";
    }

    /**
     * Returns `false` and prints an explanatory message if the given `guess` is not valid,
     * otherwise returns `true`. A guess is not valid if (1) it contains a number of characters
     * besides 5, in which case the message "Your guess must have 5 letters. Try again.", or (2) it
     * contains the correct number of characters, but one of these is outside 'A'-'Z', in which case
     * the message "Your guess cannot include the character '*'. Try again." with * replaced by the
     * first illegal character should be printed. Both messages should end with a newline. Requires
     * that `guess != null`.
     */
    static boolean isValidGuess(String guess) {
        assert guess != null;
        // throw new UnsupportedOperationException();
        if (guess.length() != 5) {
            System.out.println("Your guess must have 5 letters. Try again.");
            return false;
        }
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        for (int i = 1; i <= guess.length(); i++)
        {
            if (!alphabet.contains(guess.substring(i-1,i))){
                System.out.println("Your guess cannot include the character '" + guess.substring(i-1,i) + "'. Try again.");
                return false;
            }
        }
        return true;
    }

    /**
     * Prints the output for the given `guess`, which consists of `guess.length()` colored tiles
     * containing the characters in the guess (in order) colored according to the corresponding
     * entries in the given `colors` array (0=gray, 1=yellow, 2=green), followed by a trailing space
     * and a newline.
     */
    static void printGuessOutput(String guess, int[] colors) {
        //throw new UnsupportedOperationException();
        for (int i = 0; i < colors.length; i++){
            char j = guess.charAt(i);
            if (colors[i] == 0)
                System.out.print(grayTile(j));
            else if (colors[i] == 1)
                System.out.print(yellowTile(j));
            else if (colors[i] == 2)
                System.out.print(greenTile(j));
        }
        //System.out.print(" ");
        System.out.println();
    }

    /**
     * Returns an `int[5]` array where the value at index `i` corresponds to the color of the `i`th
     * character in the given `guess` (0=gray, 1=yellow, 2=green). A character in the `guess` is
     * colored green if that character appears in the same position in the actual `word`. A
     * character is colored yellow if it appears in a different position in the actual `word` that
     * is not already associated with another yellow or green tile. Otherwise, a character is
     * colored gray. All yellow tiles with a given letter appear to the left of all gray tiles with
     * that same letter.
     */
    public static int[] getColorArray(String guess, String word) {
        //throw new UnsupportedOperationException();
        int[] nums = new int[5];
        String added = "";
        for (int i = 0; i < guess.length(); i++){
            if (guess.substring(i,i+1).equals(word.substring(i,i+1))) {
                nums[i] = 2;
                added += guess.substring(i,i+1);
            }
        }
        for (int j = 0; j < guess.length(); j++){
            if (word.contains(guess.substring(j,j+1)) && !guess.substring(0,j).contains(guess.substring(j,j+1)))
            {
                if (nums[j]!=2 && !added.contains(guess.substring(j,j+1)))
                    nums[j] = 1;
            }
        }

        for (int k = 0; k < guess.length(); k++){
            if (nums[k] != 2 && nums[k] != 1)
                nums[k] = 0;
        }
        return nums;
    }

    /**
     * Simulates a game of "Wordell" with the given target `word`, using the given Scanner `sc` to
     * get inputs (guessed words) from the user. Over the course of 6 rounds, the game should prompt
     * the user for a guess with the console output "#. Enter a guess: " where # is the current
     * valid guess number (starting from 1), read the user's console input, and convert it to
     * uppercase. If the user gives a valid guess, a color array is printed and the prompt is made
     * for the next guess. If the user gives an invalid guess, the application should prompt the
     * user for another guess with the same guess number. If the user guesses the correct word, the
     * game should print "Congratulations! You won in # guesses." with `#` replaced by the number of
     * valid guesses, and the method should return. Otherwise, if the user runs out of guesses, the
     * game should print "Better luck next time. The word was *****.", with `*****` replaced by the
     * `word`.
     */
    static void play(String word, Scanner sc) {
        //  Use the instance method call `sc.next()` to get the guess entered by the user.
        //  throw new UnsupportedOperationException();
        boolean guessed = false;
        for (int i = 1; i <= 6; i++) {
            System.out.print(i + ". Enter a guess: ");
            String guess = sc.next().toUpperCase();
            while (!isValidGuess(guess)) {
                System.out.print(i + ". Enter a guess: ");
                guess = sc.next().toUpperCase();
            }
            printGuessOutput(guess, getColorArray(guess, word));
            if (guess.equals(word)) {
                System.out.print("Congratulations! You won in " + i + " guesses.");
                guessed = true;
                break;
            }
        }
        if (!guessed) {
            System.out.print("Better luck next time. The word was " + word + ".");
        }
    }
    /**
     * Simulates a game of "Wordell" in hard mode with the given target `word`, using the given
     * Scanner `sc` to get inputs (guessed words) from the user. Over the course of 6 rounds, the
     * game should prompt * the user for a guess with the console output "#. Enter a guess: " where
     * # is the current * valid guess number (starting from 1), read the user's console input, and
     * convert it to * uppercase. If the user gives a valid guess, a color array is printed and the
     * prompt is made for the next guess. If the user gives an invalid guess, the application should
     * prompt the user for another guess with the same guess number. In the case that a guess
     * conflicts with information from a previous guess, the message "Your guess conflicts with
     * information from the guess *****. Try again." with ***** replaced by the first guessed word
     * that causes a conflict is printed. If the user guesses the correct word, the game should
     * print "Congratulations! You won in # guesses." with the correct number of guesses filled in,
     * and the method should return. Otherwise, if the user runs out of guesses, the game should
     * print "Better luck next time. The word was *****.", with `word` in place of the *s.
     */
    static void playHardMode(String word, Scanner sc) {
        //throw new UnsupportedOperationException();
        boolean guessed = false;
        String[] before = new String[5];
        for (int i = 1; i <= 6; i++) {
            System.out.print(i + ". Enter a guess: ");
            String guess = sc.next().toUpperCase();
            if (i>1){
                for (int y=0; y<i-1; y++){
                    int[] old = getColorArray(before[y], word);
                    int[] newG = getColorArray(guess, word);
                    for (int x = 0; x<5; x++){
                        if (old[x] == 2 && newG[x] != 2){
                            System.out.println("Your guess conflicts with information from the guess " + before[y] + ". Try again.");
                            System.out.print(i + ". Enter a guess: ");
                            guess = sc.next().toUpperCase();
                            while (!isValidGuess(guess)) {
                                System.out.print(i + ". Enter a guess: ");
                                guess = sc.next().toUpperCase();
                            }
                        }
                        if (old[x] == 1 && before[y].substring(x,x+1).equals(guess.substring(x,x+1))){
                            System.out.println("Your guess conflicts with information from the guess " + before[y] + ". Try again.");
                            System.out.print(i + ". Enter a guess: ");
                            guess = sc.next().toUpperCase();
                            while (!isValidGuess(guess)) {
                                System.out.print(i + ". Enter a guess: ");
                                guess = sc.next().toUpperCase();
                            }
                        }
                        if (old[x] == 1 && !guess.contains(before[y].substring(x,x+1))){
                            System.out.println("Your guess conflicts with information from the guess " + before[y] + ". Try again.");
                            System.out.print(i + ". Enter a guess: ");
                            guess = sc.next().toUpperCase();
                            while (!isValidGuess(guess)) {
                                System.out.print(i + ". Enter a guess: ");
                                guess = sc.next().toUpperCase();
                            }
                        }
                        if (old[x] == 0 && guess.contains(before[y].substring(x,x+1))){
                            System.out.println("Your guess conflicts with information from the guess " + before[y] + ". Try again.");
                            System.out.print(i + ". Enter a guess: ");
                            guess = sc.next().toUpperCase();
                            while (!isValidGuess(guess)) {
                                System.out.print(i + ". Enter a guess: ");
                                guess = sc.next().toUpperCase();
                            }
                        }
                    }
                }
                before[i-1] = guess;
            }
            else
                before[0] = guess;

            while (!isValidGuess(guess)) {
                System.out.print(i + ". Enter a guess: ");
                guess = sc.next().toUpperCase();
            }
            printGuessOutput(guess, getColorArray(guess, word));
            if (guess.equals(word)) {
                System.out.print("Congratulations! You won in " + i + " guesses.");
                guessed = true;
                break;
            }
        }
        if (!guessed) {
            System.out.print("Better luck next time. The word was " + word + ".");
        }
    }

    /**
     * Creates a new "Wordell" game with a random target word. Uses hard mode if the "hard" command
     * line argument is supplied.
     */
    public static void main(String[] args) throws IOException {
//        boolean hardMode = (args.length == 1 && args[0].equals("hard"));
//
//        try (Scanner sc = new Scanner(System.in)) {
//            if (hardMode) {
//                playHardMode(getRandomValidWord(), sc);
//            } else {
//                play(getRandomValidWord(), sc);
//            }
//        }
    }
}
