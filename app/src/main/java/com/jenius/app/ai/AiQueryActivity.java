package com.jenius.app.ai;
import com.jenius.app.R;
import android.content.*;//Gives access to system services
import android.content.ClipboardManager; //to copy text
import android.os.Bundle;
import android.text.*;//For formatting AI messages & detecting text changes
import android.view.*;//start end center
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;//for safe resource access
import java.util.*;

public class AiQueryActivity extends AppCompatActivity {
    private LinearLayout chatContainer;//display
    private LinearLayout quickCommandsContainer;
    private LinearLayout historyContainer;
    private LinearLayout historySection;
    private EditText etMessage;
    private ImageButton btnSend;
    private Button btnClearHistory;
    private ScrollView scrollView;
    private List<ChatMessage> chatHistory = new ArrayList<>();
    private StringBuilder conversationContext = new StringBuilder();
    private ChatHistoryManager historyManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aiquery);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        //if (SDK version >= 21) {
        //    Make my screen fullscreen
        //    Allow layout to extend behind the status bar
        //    Keep layout stable
        //}
        chatContainer = findViewById(R.id.chatContainer);
        quickCommandsContainer = findViewById(R.id.quickCommandsContainer);
        historyContainer = findViewById(R.id.historyContainer);
        historySection = findViewById(R.id.historySection);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnClearHistory = findViewById(R.id.btnClearHistory);
        scrollView = findViewById(R.id.scrollView);
        historyManager = new ChatHistoryManager(this);
        btnSend.setOnClickListener(v -> sendMessage());
        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            sendMessage();
            return true;
        });
        btnClearHistory.setOnClickListener(v -> {
            historyManager.clearHistory();
            historyContainer.removeAllViews();
            historySection.setVisibility(View.GONE);
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
        });
        setupQuickCommands();
        loadChatHistory();
        addWelcomeMessage();
    }
    private void setupQuickCommands() {
        List<String> commands = ChatHistoryManager.getQuickCommands();
        for (String command : commands) {
            Button btn = new Button(this);
            btn.setText(command);
            btn.setTextSize(12);
            btn.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            btn.setBackgroundResource(R.drawable.btn_style_blue);
            btn.setPadding(16, 8, 16, 8);
            btn.setAllCaps(false);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 8);
            btn.setLayoutParams(params);
            btn.setOnClickListener(v -> {
                etMessage.setText(command);
                sendMessage();
            });
            quickCommandsContainer.addView(btn);
        }
    }
    private void loadChatHistory() {
        Set<String> history = historyManager.getHistory();
        if (!history.isEmpty()) {
            historySection.setVisibility(View.VISIBLE);
            for (String message : history) {
                addHistoryItem(message);
            }
        }
    }
    private void addHistoryItem(String message) {
        Button btn = new Button(this);
        btn.setText(message);
        btn.setTextSize(12);
        btn.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        btn.setBackgroundResource(R.drawable.edittext_bg);
        btn.setPadding(12, 8, 12, 8);
        btn.setAllCaps(false);
        btn.setGravity(Gravity.START);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 8);
        btn.setLayoutParams(params);
        btn.setOnClickListener(v -> {
            etMessage.setText(message);
            sendMessage();
        });
        historyContainer.addView(btn);
    }
    private void addWelcomeMessage() {
        addMessageToChat("👋 Welcome! I'm your Java programming assistant. I can help with:\n\n" +
                "• Java concepts & syntax\n" +
                "• Code debugging\n" +
                "• Code completion\n" +
                "• Problem solving\n\n" +
                "Use quick commands below or type your question!",
                ChatMessage.TYPE_AI);
    }
    private void sendMessage() {
        String message = etMessage.getText().toString().trim();
        if (message.isEmpty()) {
            return;
        }
        historyManager.saveMessage(message);
        if (historySection.getVisibility() == View.GONE) {
            historySection.setVisibility(View.VISIBLE);
        }
        addHistoryItem(message);
        etMessage.setText("");
        addMessageToChat(message, ChatMessage.TYPE_USER);
        chatHistory.add(new ChatMessage(message, ChatMessage.TYPE_USER));
        showTypingIndicator();
        GeminiService geminiService = GeminiService.getInstance(this);
        geminiService.sendMessage(message, new GeminiService.GeminiResponseCallback() {
            @Override
            public void onSuccess(String response) {
                hideTypingIndicator();
                addMessageToChat(response, ChatMessage.TYPE_AI);
                chatHistory.add(new ChatMessage(response, ChatMessage.TYPE_AI));
                updateConversationContext(message, response);
            }
            @Override
            public void onFailure(String error) {
                hideTypingIndicator();
                addMessageToChat("Sorry, I encountered an error: " + error, ChatMessage.TYPE_AI);
            }
        });
    }
    private void updateConversationContext(String userMessage, String aiResponse) {
        conversationContext.append("User: ").append(userMessage).append("\n");
        conversationContext.append("Assistant: ").append(aiResponse).append("\n\n");
        if (conversationContext.length() > 2000) {
            conversationContext = new StringBuilder(conversationContext.substring(conversationContext.length() - 1500));
        }
    }
    private void addMessageToChat(String message, int type) {
        runOnUiThread(() -> {
            LinearLayout messageLayout = new LinearLayout(this);
            messageLayout.setOrientation(LinearLayout.HORIZONTAL);
            messageLayout.setPadding(16, 8, 16, 8);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            messageLayout.setLayoutParams(layoutParams);
            if (type == ChatMessage.TYPE_USER) {
                messageLayout.setGravity(Gravity.END);
                TextView userMessage = new TextView(this);
                userMessage.setText(message);
                userMessage.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                userMessage.setTextSize(15);
                userMessage.setBackgroundResource(R.drawable.bubble_right);
                userMessage.setPadding(20, 16, 20, 16);
                userMessage.setMaxWidth((int) (getResources().getDisplayMetrics().widthPixels * 0.75));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                userMessage.setLayoutParams(params);
                messageLayout.addView(userMessage);
            } else {
                messageLayout.setGravity(Gravity.START);
                ImageView avatar = new ImageView(this);
                avatar.setImageResource(R.drawable.ic_ai_assistant);
                avatar.setLayoutParams(new LinearLayout.LayoutParams(40, 40));
                avatar.setPadding(0, 0, 8, 0);
                messageLayout.addView(avatar);
                LinearLayout messageContainer = new LinearLayout(this);
                messageContainer.setOrientation(LinearLayout.VERTICAL);
                TextView aiMessage = new TextView(this);
                SpannableString formattedMessage = ChatMessageFormatter.formatMessage(message, this);
                aiMessage.setText(formattedMessage);
                aiMessage.setTextColor(ContextCompat.getColor(this, android.R.color.black));
                aiMessage.setTextSize(15);
                aiMessage.setBackgroundResource(R.drawable.bubble_left);
                aiMessage.setPadding(20, 16, 20, 16);
                aiMessage.setMaxWidth((int) (getResources().getDisplayMetrics().widthPixels * 0.75));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                aiMessage.setLayoutParams(params);
                Button btnCopy = new Button(this);
                btnCopy.setText("📋 Copy");
                btnCopy.setTextSize(10);
                btnCopy.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                btnCopy.setBackgroundResource(R.drawable.btn_style_blue);
                btnCopy.setPadding(8, 4, 8, 4);
                btnCopy.setAllCaps(false);
                btnCopy.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                btnCopy.setOnClickListener(v -> copyToClipboard(message));
                messageContainer.addView(aiMessage);
                messageContainer.addView(btnCopy);
                messageLayout.addView(messageContainer);
            }
            chatContainer.addView(messageLayout);
            scrollToBottom();
        });
    }
    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("AI Response", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied to clipboard!", Toast.LENGTH_SHORT).show();
        etMessage.setText(text);
    }
    private TextView typingIndicator;
    private void showTypingIndicator() {
        runOnUiThread(() -> {
            if (typingIndicator == null) {
                typingIndicator = new TextView(this);
                typingIndicator.setText("AI is typing...");
                typingIndicator.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
                typingIndicator.setTextSize(14);
                typingIndicator.setPadding(20, 16, 20, 16);
                typingIndicator.setBackgroundResource(R.drawable.bubble_left);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(16, 8, 16, 8);
                typingIndicator.setLayoutParams(params);
            }
            chatContainer.addView(typingIndicator);
            scrollToBottom();
        });
    }
    private void hideTypingIndicator() {
        runOnUiThread(() -> {
            if (typingIndicator != null && typingIndicator.getParent() != null) {
                ((ViewGroup) typingIndicator.getParent()).removeView(typingIndicator);
            }
        });
    }
    private void scrollToBottom() {
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
//| Variable                 | Type         | Why declared                 | From library                  |
//| ------------------------ | ------------ | ---------------------------- | ----------------------------- |
//| `chatContainer`          | LinearLayout | Holds messages               | `android.widget.LinearLayout` |
//| `quickCommandsContainer` | LinearLayout | Holds suggestion buttons     | `android.widget.LinearLayout` |
//| `historyContainer`       | LinearLayout | Holds past chat buttons      | `android.widget.LinearLayout` |
//| `historySection`         | LinearLayout | Parent section for history   | `android.widget.LinearLayout` |
//| `etMessage`              | EditText     | To type user message         | `android.widget.EditText`     |
//| `btnSend`                | ImageButton  | Send message button          | `android.widget.ImageButton`  |
//| `btnClearHistory`        | Button       | To clear history             | `android.widget.Button`       |
//| `scrollView`             | ScrollView   | For scrolling chat to bottom | `android.widget.ScrollView`   |
//| Variable              | Type               | Why declared                       | From library                           |
//| --------------------- | ------------------ | ---------------------------------- | -------------------------------------- |
//| `chatHistory`         | List<ChatMessage>  | Stores conversation list in memory | `java.util.List` `java.util.ArrayList` |
//| `conversationContext` | StringBuilder      | Builds large chat context          | `java.lang.StringBuilder`              |
//| `historyManager`      | ChatHistoryManager | Manages stored history             | Project class                          |
//| `typingIndicator`     | TextView           | Shows "AI typing…" UI              | `android.widget.TextView`              |