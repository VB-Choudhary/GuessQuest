package com.guessquest.common;

/**
 * Base checked exception for domain and protocol errors in GuessQuest.
 */
public class GuessQuestException extends Exception {
    public GuessQuestException(String message) {
        super(message);
    }

    public GuessQuestException(String message, Throwable cause) {
        super(message, cause);
    }
}
