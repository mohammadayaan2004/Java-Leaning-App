package com.jenius.app.home;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.jenius.app.learn.LearnActivity;
import com.jenius.app.editor.IdeActivity;
import com.jenius.app.ai.AiQueryActivity;
import com.jenius.app.quiz.QuizSelectionActivity;
import com.jenius.app.settings.SettingsActivity;
import com.jenius.app.R;
public class HomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Button learnBtn = findViewById(R.id.learnBtn);
        Button ideBtn = findViewById(R.id.ideBtn);
        Button aiBtn = findViewById(R.id.aiBtn);
        Button quizBtn = findViewById(R.id.quizBtn);
        Button btnSettings = findViewById(R.id.btnSettings);
        learnBtn.setOnClickListener(v -> startActivity(new Intent(this, LearnActivity.class)));
        ideBtn.setOnClickListener(v -> startActivity(new Intent(this, IdeActivity.class)));
        aiBtn.setOnClickListener(v -> startActivity(new Intent(this, AiQueryActivity.class)));
        quizBtn.setOnClickListener(v -> startActivity(new Intent(this, QuizSelectionActivity.class)));
        btnSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
    }
}