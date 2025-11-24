//This file is also a Singleton, just like QuizDataHolder, but it stores quiz results, not questions.
//
//👉 It temporarily stores the user's quiz results
//👉 So that your ResultActivity can access them
//👉 Without passing large data through Intents
package com.jenius.app.quiz;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.List;
import com.jenius.app.R;
public class ReviewActivity extends AppCompatActivity {
    private LinearLayout reviewContainer;
    private ScrollView scrollView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        reviewContainer = findViewById(R.id.reviewContainer);
        scrollView = findViewById(R.id.scrollView);
        List<QuizActivity.QuestionResult> results = ResultDataHolder.getInstance().getResults();
        if (results == null || results.isEmpty()) {
            TextView noDataText = new TextView(this);
            noDataText.setText("No review data available.");
            noDataText.setTextSize(16);
            noDataText.setPadding(32, 32, 32, 32);
            reviewContainer.addView(noDataText);
        } else {
            displayReview(results);
        }
    }
    private void displayReview(List<QuizActivity.QuestionResult> results) {
        for (int i = 0; i < results.size(); i++) {
            QuizActivity.QuestionResult result = results.get(i);
            CardView card = createQuestionCard(result, i + 1);
            reviewContainer.addView(card);
        }
    }
    private CardView createQuestionCard(QuizActivity.QuestionResult result, int questionNumber) {
        CardView card = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(16, 8, 16, 16);
        card.setLayoutParams(cardParams);
        card.setRadius(12);
        card.setCardElevation(4);
        card.setCardBackgroundColor(Color.WHITE);
        LinearLayout cardContent = new LinearLayout(this);
        cardContent.setOrientation(LinearLayout.VERTICAL);
        cardContent.setPadding(20, 20, 20, 20);
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setPadding(0, 0, 0, 12);
        TextView questionNum = new TextView(this);
        questionNum.setText("Question " + questionNumber);
        questionNum.setTextSize(18);
        questionNum.setTypeface(null, android.graphics.Typeface.BOLD);
        questionNum.setTextColor(Color.parseColor("#3D0C5F"));
        LinearLayout.LayoutParams numParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
        questionNum.setLayoutParams(numParams);
        headerLayout.addView(questionNum);
        TextView statusText = new TextView(this);
        if (result.isCorrect) {
            statusText.setText("✅ Correct");
            statusText.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            statusText.setText("❌ Incorrect");
            statusText.setTextColor(Color.parseColor("#F44336"));
        }
        statusText.setTextSize(16);
        statusText.setTypeface(null, android.graphics.Typeface.BOLD);
        headerLayout.addView(statusText);
        cardContent.addView(headerLayout);
        TextView questionText = new TextView(this);
        questionText.setText(result.question.getQuestion());
        questionText.setTextSize(16);
        questionText.setTextColor(Color.BLACK);
        questionText.setPadding(0, 0, 0, 12);
        cardContent.addView(questionText);
        if (!result.question.isMCQ() && result.question.getCodeSnippet() != null 
                && !result.question.getCodeSnippet().isEmpty()) {
            TextView codeText = new TextView(this);
            codeText.setText(result.question.getCodeSnippet());
            codeText.setTextSize(14);
            codeText.setTypeface(android.graphics.Typeface.MONOSPACE);
            codeText.setBackgroundColor(Color.parseColor("#F5F5F5"));
            codeText.setPadding(12, 12, 12, 12);
            codeText.setTextColor(Color.parseColor("#333333"));
            LinearLayout.LayoutParams codeParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            codeParams.setMargins(0, 0, 0, 12);
            codeText.setLayoutParams(codeParams);
            cardContent.addView(codeText);
        }
        if (result.question.isMCQ()) {
            String[] options = result.question.getOptions();
            for (int j = 0; j < options.length; j++) {
                TextView optionText = new TextView(this);
                String optionLabel = (char) ('A' + j) + ". " + options[j];
                optionText.setText(optionLabel);
                optionText.setTextSize(14);
                optionText.setPadding(8, 4, 8, 4);
                if (options[j].equals(result.question.getCorrectAnswer())) {
                    optionText.setBackgroundColor(Color.parseColor("#E8F5E9"));
                    optionText.setTextColor(Color.parseColor("#2E7D32"));
                    optionText.setText(optionLabel + " ✓");
                }
                if (!result.isCorrect && options[j].equals(result.userAnswer)) {
                    optionText.setBackgroundColor(Color.parseColor("#FFEBEE"));
                    optionText.setTextColor(Color.parseColor("#C62828"));
                }
                cardContent.addView(optionText);
            }
        }
        TextView userAnswerLabel = new TextView(this);
        userAnswerLabel.setText("Your Answer:");
        userAnswerLabel.setTextSize(14);
        userAnswerLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        userAnswerLabel.setPadding(0, 12, 0, 4);
        userAnswerLabel.setTextColor(Color.BLACK);
        cardContent.addView(userAnswerLabel);
        TextView userAnswerText = new TextView(this);
        if (result.question.isMCQ()) {
            userAnswerText.setText(result.userAnswer);
            userAnswerText.setTextSize(14);
            userAnswerText.setPadding(8, 4, 8, 8);
        } else {
            String userAnswer = result.userAnswer.isEmpty() ? "(No answer provided)" : result.userAnswer;
            userAnswerText.setTypeface(android.graphics.Typeface.MONOSPACE);
            userAnswerText.setText(userAnswer);
            userAnswerText.setTextSize(13);
            userAnswerText.setPadding(12, 12, 12, 12);
        }
        userAnswerText.setBackgroundColor(Color.parseColor("#F5F5F5"));
        userAnswerText.setTextColor(Color.BLACK);
        cardContent.addView(userAnswerText);
        TextView correctAnswerLabel = new TextView(this);
        correctAnswerLabel.setText("Correct Answer:");
        correctAnswerLabel.setTextSize(14);
        correctAnswerLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        correctAnswerLabel.setPadding(0, 12, 0, 4);
        correctAnswerLabel.setTextColor(Color.BLACK);
        cardContent.addView(correctAnswerLabel);
        TextView correctAnswerText = new TextView(this);
        String correctAnswer = result.question.getCorrectAnswer();
        if (!result.question.isMCQ()) {
            if (correctAnswer == null || correctAnswer.isEmpty()) {
                String codeSnippet = result.question.getCodeSnippet();
                if (codeSnippet != null && !codeSnippet.isEmpty()) {
                    correctAnswer = "See explanation for the correct solution.";
                } else {
                    correctAnswer = "No correct answer provided";
                }
            }
            correctAnswerText.setTypeface(android.graphics.Typeface.MONOSPACE);
            correctAnswerText.setText(correctAnswer);
            correctAnswerText.setTextSize(13);
            correctAnswerText.setPadding(12, 12, 12, 12);
            correctAnswerText.setBackgroundColor(Color.parseColor("#E8F5E9"));
            correctAnswerText.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            correctAnswerText.setText(correctAnswer != null && !correctAnswer.isEmpty() ? correctAnswer : "No correct answer provided");
            correctAnswerText.setTextSize(14);
            correctAnswerText.setPadding(8, 4, 8, 8);
            correctAnswerText.setBackgroundColor(Color.parseColor("#E8F5E9"));
            correctAnswerText.setTextColor(Color.parseColor("#2E7D32"));
        }
        cardContent.addView(correctAnswerText);
        if (result.question.getExplanation() != null && !result.question.getExplanation().isEmpty()) {
            TextView explanationLabel = new TextView(this);
            explanationLabel.setText("Explanation:");
            explanationLabel.setTextSize(14);
            explanationLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            explanationLabel.setPadding(0, 12, 0, 4);
            explanationLabel.setTextColor(Color.BLACK);
            cardContent.addView(explanationLabel);
            TextView explanationText = new TextView(this);
            String explanation = result.question.getExplanation();
            explanation = explanation
                    .replace("```java", "")
                    .replace("```json", "")
                    .replace("```", "")
                    .replace("'''", " ")
                    .replace("**", "")
                    .replace("__", "")
                    .replace("*", "")
                    .replaceAll("\\{[\\s]*\"isCorrect\"[^}]*\\}", "")
                    .replaceAll("\"explanation\":\\s*\"", "")
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .replace("\\'", "'")
                    .replaceAll("\\s+", " ")
                    .trim();
            explanationText.setText(explanation);
            explanationText.setTextSize(14);
            explanationText.setPadding(8, 4, 8, 8);
            explanationText.setBackgroundColor(Color.parseColor("#FFF9E6"));
            explanationText.setTextColor(Color.BLACK);
            cardContent.addView(explanationText);
        }
        card.addView(cardContent);
        return card;
    }
}
