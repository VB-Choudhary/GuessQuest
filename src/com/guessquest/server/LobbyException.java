package com.guessquest.server;

import com.guessquest.common.GuessQuestException;

/**
 * Thrown when an illegal lobby operation occurs (e.g. duplicate username, starting without readiness).
 */
public class LobbyException extends GuessQuestException {
    public LobbyException(String message) {
        super(message);
    }
}
