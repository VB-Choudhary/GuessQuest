package com.guessquest.common;

import java.io.Serializable;

/**
 * Standard message packet envelope for all GuessQuest TCP communications.
 * Sent over ObjectOutputStream / ObjectInputStream.
 */
public class Message implements Serializable {

    private static final long serialVersionUID = 294001L;

    private final MessageType type;
    private final String sender;
    private final Serializable payload;
    private final long timestamp;

    public Message(MessageType type, String sender, Serializable payload) {
        this.type = type;
        this.sender = sender;
        this.payload = payload;
        this.timestamp = System.currentTimeMillis();
    }

    public Message(MessageType type, String sender) {
        this(type, sender, null);
    }

    public MessageType getType() {
        return type;
    }

    public String getSender() {
        return sender;
    }

    public Serializable getPayload() {
        return payload;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Message{" +
                "type=" + type +
                ", sender='" + sender + '\'' +
                ", payload=" + (payload != null ? payload.getClass().getSimpleName() : "null") +
                ", timestamp=" + timestamp +
                '}';
    }
}
