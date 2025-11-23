package com.jenius.app.ai;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public class ChatHistoryManager {
    private static final String PREFS_NAME = "ChatHistory";
    private static final String KEY_HISTORY = "chat_history";
    private static final int MAX_HISTORY = 10;
    private SharedPreferences prefs;
    public ChatHistoryManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    public void saveMessage(String message) {
        Set<String> history = getHistory();
        history.add(message);
        if (history.size() > MAX_HISTORY) {
            List<String> list = new ArrayList<>(history);
            history = new HashSet<>(list.subList(list.size() - MAX_HISTORY, list.size()));
        }
        prefs.edit().putStringSet(KEY_HISTORY, history).apply();
    }
    public Set<String> getHistory() {
        return prefs.getStringSet(KEY_HISTORY, new HashSet<>());
    }
    public void clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }
    public static List<String> getQuickCommands() {
        List<String> commands = new ArrayList<>();
        commands.add("What is inheritance?");
        commands.add("Explain polymorphism");
        commands.add("How to use ArrayList?");
        commands.add("What is exception handling?");
        commands.add("Explain multithreading");
        commands.add("What are Java collections?");
        commands.add("How to debug Java code?");
        commands.add("Explain OOP concepts");
        return commands;
    }
}