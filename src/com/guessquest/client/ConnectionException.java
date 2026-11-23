package com.guessquest.client;

import com.guessquest.common.GuessQuestException;

/**
 * Thrown when network connection, timeout, or socket handshaking fails.
 */
public class ConnectionException extends GuessQuestException {
    public ConnectionException(String message) {
        super(message);
    }

    public ConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
