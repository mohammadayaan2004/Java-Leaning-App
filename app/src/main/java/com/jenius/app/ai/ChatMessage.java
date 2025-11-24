package com.jenius.app.ai;
public class ChatMessage {
    public static final int TYPE_USER = 0;
    public static final int TYPE_AI = 1;
    public static final int TYPE_SYSTEM = 2;
    private String message;
    private int type;
    private long timestamp;
    public ChatMessage(String message, int type) {
        this.message = message;
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }
    public String getMessage() {
        return message;
    }
    public int getType() {
        return type;
    }
    public long getTimestamp() {
        return timestamp;
    }
    public void setMessage(String message) {
        this.message = message;
    }
}
//ChatMessage is a model class that stores one chat message with its text, type (user/AI/system), and timestamp. It helps the chat system manage and display messages properly inside the app.
//
