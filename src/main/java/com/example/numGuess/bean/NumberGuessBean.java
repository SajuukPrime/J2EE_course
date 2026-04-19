package com.example.numGuess.bean;

import java.io.Serializable;
import java.util.Random;

public class NumberGuessBean implements Serializable {
    private int randomNumber;
    private String hint;
    private int numGuesses;
    private boolean success;
    private int guess;

    public NumberGuessBean() {
        reset();
    }

    public void reset() {
        this.randomNumber = new Random().nextInt(100) + 1;
        this.numGuesses = 0;
        this.success = false;
        this.hint = "";
    }

    public void setGuess(String guessStr) {
        try {
            this.guess = Integer.parseInt(guessStr.trim());
            this.numGuesses++;
            if (this.guess == this.randomNumber) {
                this.success = true;
                this.hint = "";
            } else if (this.guess > this.randomNumber) {
                this.hint = "lower";
            } else {
                this.hint = "higher";
            }
        } catch (NumberFormatException e) {
            this.hint = "a valid number between 1 and 100";
        }
    }

    public int getGuess() { return guess; }
    public String getHint() { return hint; }
    public int getNumGuesses() { return numGuesses; }
    public boolean getSuccess() { return success; }
    public void setRandomNumber(int randomNumber) { this.randomNumber = randomNumber; }
    public void setHint(String hint) { this.hint = hint; }
    public void setNumGuesses(int numGuesses) { this.numGuesses = numGuesses; }
    public void setSuccess(boolean success) { this.success = success; }
    public int getRandomNumber() { return randomNumber; }
}