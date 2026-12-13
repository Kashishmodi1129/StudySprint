package com.studysprint.app.model;

/**
 * Represents a message in the Taskbot local assistant conversation.
 */
public class ChatMessage {
    private final String id;
    private final String text;
    private final boolean fromUser;
    private final String timestamp;

    public ChatMessage(String id, String text, boolean fromUser, String timestamp) {
        this.id = id;
        this.text = text;
        this.fromUser = fromUser;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getText() { return text; }
    public boolean isFromUser() { return fromUser; }
    public String getTimestamp() { return timestamp; }
}
