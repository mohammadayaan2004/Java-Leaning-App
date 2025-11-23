package com.jenius.app.settings;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.jenius.app.auth.LoginActivity;
import com.jenius.app.ai.ChatHistoryManager;
import com.jenius.app.R;
public class SettingsActivity extends AppCompatActivity {
    private Button btnLogout, btnClearChat;
    private TextView tvUserEmail;
    private FirebaseAuth mAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        mAuth = FirebaseAuth.getInstance();
        btnLogout = findViewById(R.id.btnLogout);
        btnClearChat = findViewById(R.id.btnClearChat);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        if (mAuth.getCurrentUser() != null && mAuth.getCurrentUser().getEmail() != null) {
            tvUserEmail.setText(mAuth.getCurrentUser().getEmail());
        } else {
            tvUserEmail.setText("Not logged in");
        }
        btnLogout.setOnClickListener(v -> showLogoutDialog());
        btnClearChat.setOnClickListener(v -> clearChatHistory());
    }
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> performLogout())
                .setNegativeButton("No", null)
                .show();
    }
    private void performLogout() {
        mAuth.signOut();
        SharedPreferences prefs = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        prefs.edit().clear().apply();
        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
    }
    private void clearChatHistory() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Chat History")
                .setMessage("Are you sure you want to clear all chat history?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    ChatHistoryManager historyManager = new ChatHistoryManager(this);
                    historyManager.clearHistory();
                    Toast.makeText(this, "Chat history cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }
}