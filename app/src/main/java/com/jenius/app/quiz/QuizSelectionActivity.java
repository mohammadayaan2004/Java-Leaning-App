package com.jenius.app.quiz;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.jenius.app.R;
public class QuizSelectionActivity extends AppCompatActivity {
    private Spinner spinnerTopic, spinnerDifficulty;
    private SeekBar seekBarQuestions;
    private TextView tvQuestionCount, tvLoading;
    private Button btnStartQuiz;
    private ProgressBar progressBar;
    private int numQuestions = 5;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_selection);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        spinnerTopic = findViewById(R.id.spinnerTopic);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        seekBarQuestions = findViewById(R.id.seekBarQuestions);
        tvQuestionCount = findViewById(R.id.tvQuestionCount);
        btnStartQuiz = findViewById(R.id.btnStartQuiz);
        progressBar = findViewById(R.id.progressBar);
        tvLoading = findViewById(R.id.tvLoading);
        ArrayAdapter<CharSequence> topicAdapter = ArrayAdapter.createFromResource(
                this, R.array.java_topics, android.R.layout.simple_spinner_item);
        topicAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTopic.setAdapter(topicAdapter);
        ArrayAdapter<CharSequence> difficultyAdapter = ArrayAdapter.createFromResource(
                this, R.array.difficulty_levels, android.R.layout.simple_spinner_item);
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(difficultyAdapter);
        seekBarQuestions.setMax(15);
        seekBarQuestions.setProgress(0);
        tvQuestionCount.setText("Questions: 5");
        seekBarQuestions.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                numQuestions = progress + 5;
                tvQuestionCount.setText("Questions: " + numQuestions);
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        btnStartQuiz.setOnClickListener(v -> {
            String topic = spinnerTopic.getSelectedItem().toString();
            String difficulty = spinnerDifficulty.getSelectedItem().toString();
            progressBar.setVisibility(View.VISIBLE);
            tvLoading.setVisibility(View.VISIBLE);
            btnStartQuiz.setEnabled(false);
            QuizDataHolder.getInstance().clear();
            QuestionBank.generateQuestions(this, topic, difficulty, numQuestions, 
                    questions -> {
                        progressBar.setVisibility(View.GONE);
                        tvLoading.setVisibility(View.GONE);
                        btnStartQuiz.setEnabled(true);
                        if (questions != null && !questions.isEmpty()) {
                            Intent intent = new Intent(QuizSelectionActivity.this, QuizActivity.class);
                            intent.putExtra("topic", topic);
                            intent.putExtra("difficulty", difficulty);
                            intent.putExtra("numQuestions", numQuestions);
                            QuizDataHolder.getInstance().setQuestions(questions);
                            startActivity(intent);
                        } else {
                            android.widget.Toast.makeText(QuizSelectionActivity.this, 
                                "Failed to generate questions. Please try again.", 
                                android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}
//Your flow is likely:
//
//1️⃣ Generate questions in Activity A
//2️⃣ Start QuizActivity (Activity B)
//3️⃣ Show questions
//4️⃣ Move to ResultActivity (Activity C)
//👉 This class stores your quiz questions in memory
//👉 It allows all Activities to access the same question list
//👉 It is a Singleton (only one object exists)