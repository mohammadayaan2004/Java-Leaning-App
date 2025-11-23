package com.jenius.app.quiz;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.jenius.app.quiz.ReviewActivity;
import com.jenius.app.quiz.QuizSelectionActivity;
import com.jenius.app.home.HomeActivity;
import com.jenius.app.R;
public class ResultActivity extends AppCompatActivity {
    private TextView tvResultEmoji, tvResultTitle, tvScore, tvPercentage;
    private TextView tvCorrect, tvWrong, tvTotal, tvTopic, tvDifficulty, tvPerformanceMessage;
    private Button btnReviewAnswers, btnRetakeQuiz, btnHome;
    private boolean isFromLearnPage = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        tvResultEmoji = findViewById(R.id.tvResultEmoji);
        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvScore = findViewById(R.id.tvScore);
        tvPercentage = findViewById(R.id.tvPercentage);
        tvCorrect = findViewById(R.id.tvCorrect);
        tvWrong = findViewById(R.id.tvWrong);
        tvTotal = findViewById(R.id.tvTotal);
        tvTopic = findViewById(R.id.tvTopic);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvPerformanceMessage = findViewById(R.id.tvPerformanceMessage);
        btnReviewAnswers = findViewById(R.id.btnReviewAnswers);
        btnRetakeQuiz = findViewById(R.id.btnRetakeQuiz);
        btnHome = findViewById(R.id.btnHome);
        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);
        String topic = getIntent().getStringExtra("topic");
        String difficulty = getIntent().getStringExtra("difficulty");
        isFromLearnPage = getIntent().getBooleanExtra("fromLearnPage", false);
        int correct = score;
        int wrong = total - score;
        double percentage = total > 0 ? (score * 100.0 / total) : 0;
        tvScore.setText(score + "/" + total);
        tvPercentage.setText(String.format("%.1f%%", percentage));
        tvCorrect.setText(String.valueOf(correct));
        tvWrong.setText(String.valueOf(wrong));
        tvTotal.setText(String.valueOf(total));
        tvTopic.setText(topic != null ? topic : "Unknown");
        tvDifficulty.setText(difficulty != null ? difficulty : "Unknown");
        if (percentage >= 80) {
            tvResultEmoji.setText("🎉");
            tvResultTitle.setText("Excellent!");
            tvPerformanceMessage.setText("Outstanding performance! You have a strong understanding of " + topic + ".");
        } else if (percentage >= 60) {
            tvResultEmoji.setText("👍");
            tvResultTitle.setText("Good Job!");
            tvPerformanceMessage.setText("Well done! You're making good progress. Keep practicing to improve further.");
        } else if (percentage >= 40) {
            tvResultEmoji.setText("📚");
            tvResultTitle.setText("Keep Learning!");
            tvPerformanceMessage.setText("You're on the right track! Review the topics and try again to improve your score.");
        } else {
            tvResultEmoji.setText("💪");
            tvResultTitle.setText("Don't Give Up!");
            tvPerformanceMessage.setText("Practice makes perfect! Review the concepts and take the quiz again.");
        }
        btnReviewAnswers.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, ReviewActivity.class);
            startActivity(intent);
        });
        btnRetakeQuiz.setOnClickListener(v -> {
            if (isFromLearnPage) {
                QuizDataHolder.getInstance().clear();
                finish();
            } else {
                Intent intent = new Intent(ResultActivity.this, QuizSelectionActivity.class);
                intent.putExtra("topic", topic);
                intent.putExtra("difficulty", difficulty);
                startActivity(intent);
                finish();
            }
        });
        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}
