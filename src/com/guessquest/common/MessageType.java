package com.guessquest.common;

/**
 * Message types for the GuessQuest client-server protocol.
 * Every network packet encapsulates one of these action types.
 */
public enum MessageType {
    // Handshake and Authentication
    JOIN_REQUEST,
    JOIN_ACCEPT,
    JOIN_REJECT,

    // Lobby State Synchronization
    LOBBY_UPDATE,
    READY_TOGGLE,
    SETTINGS_UPDATE,
    KICK_REQUEST,
    KICKED,
    START_GAME_REQUEST,

    // Active Game & Round Progression
    ROUND_START,
    ROUND_TICK,
    ROUND_HINT,
    GUESS_SUBMIT,
    GUESS_FEEDBACK,
    PLAYER_SOLVED,
    ROUND_END,

    // Match Conclusion & Play Again
    MATCH_OVER,
    PLAY_AGAIN_REQUEST,
    PLAY_AGAIN_SYNC,

    // Connection Health & Lifecycle
    PING,
    PONG,
    SERVER_SHUTDOWN
}
