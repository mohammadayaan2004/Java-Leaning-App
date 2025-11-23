package com.jenius.app.learn;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.List;
import com.jenius.app.R;
public class TopicDetailActivity extends AppCompatActivity {
    private int currentTopicIndex = 0;
    private List<LearnActivity.LearnTopic> allTopics;
    private TextView tvContent;
    private Button btnPrevious, btnNext;
    private ViewGroup contentContainer;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_topic_detail);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        allTopics = LearnActivity.createTopicsList();
        String topic = getIntent().getStringExtra("topic");
        String content = getIntent().getStringExtra("content");
        String level = getIntent().getStringExtra("level");
        for (int i = 0; i < allTopics.size(); i++) {
            if (allTopics.get(i).getTitle().equals(topic)) {
                currentTopicIndex = i;
                break;
            }
        }
        TextView tvTopic = findViewById(R.id.tvTopic);
        tvContent = findViewById(R.id.tvContent);
        TextView tvLevel = findViewById(R.id.tvLevel);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        Button btnStartTopicQuiz = findViewById(R.id.btnStartTopicQuiz);
        btnPrevious.setOnClickListener(v -> navigateToPrevious());
        btnNext.setOnClickListener(v -> navigateToNext());
        btnStartTopicQuiz.setOnClickListener(v -> startTopicQuiz());
        updateNavigationButtons();
        if (content != null) {
            content = content.replace("'''", " ")
                             .replace("**", " ")
                             .replace("```java", "")
                             .replace("```", "")
                             .trim();
        }
        tvTopic.setText(topic);
        tvLevel.setText("Level: " + level);
        displayContentWithCodeOutput(content);
    }
    private void displayContentWithCodeOutput(String content) {
        if (content == null || content.isEmpty()) {
            if (contentContainer != null) {
                contentContainer.removeAllViews();
                TextView noContent = new TextView(this);
                noContent.setText("No content available.");
                noContent.setTextSize(16);
                noContent.setTextColor(Color.parseColor("#333333"));
                contentContainer.addView(noContent);
            } else {
                tvContent.setText("No content available.");
            }
            return;
        }
        if (contentContainer != null) {
            contentContainer.removeAllViews();
        }
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(0, 0, 0, 0);
        String[] parts = content.split("EXAMPLE CODE:|OUTPUT\\s*\\([^)]*\\):|OUTPUT:");
        if (parts.length > 0 && !parts[0].trim().isEmpty()) {
            TextView descText = new TextView(this);
            descText.setText(parts[0].trim());
            descText.setTextSize(16);
            descText.setTextColor(Color.parseColor("#333333"));
            descText.setPadding(0, 0, 0, 16);
            descText.setLineSpacing(6, 1);
            contentLayout.addView(descText);
        }
        if (parts.length > 1) {
            String code = parts[1].trim();
            if (!code.isEmpty()) {
                CardView codeCard = new CardView(this);
                codeCard.setRadius(12);
                codeCard.setCardElevation(4);
                codeCard.setCardBackgroundColor(Color.parseColor("#E3F2FD"));
                LinearLayout codeLayout = new LinearLayout(this);
                codeLayout.setOrientation(LinearLayout.VERTICAL);
                codeLayout.setPadding(16, 16, 16, 16);
                TextView codeLabel = new TextView(this);
                codeLabel.setText("💻 CODE:");
                codeLabel.setTextSize(14);
                codeLabel.setTextColor(Color.parseColor("#1976D2"));
                codeLabel.setTypeface(null, android.graphics.Typeface.BOLD);
                codeLabel.setPadding(0, 0, 0, 8);
                codeLayout.addView(codeLabel);
                TextView codeText = new TextView(this);
                codeText.setText(code);
                codeText.setTextSize(13);
                codeText.setTypeface(android.graphics.Typeface.MONOSPACE);
                codeText.setTextColor(Color.parseColor("#0D47A1"));
                codeText.setBackgroundColor(Color.parseColor("#FFFFFF"));
                codeText.setPadding(12, 12, 12, 12);
                codeText.setLineSpacing(4, 1);
                codeLayout.addView(codeText);
                codeCard.addView(codeLayout);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 0, 0, 16);
                codeCard.setLayoutParams(params);
                contentLayout.addView(codeCard);
            }
        }
        if (parts.length > 2) {
            String output = parts[2].trim();
            if (!output.isEmpty()) {
                CardView outputCard = new CardView(this);
                outputCard.setRadius(12);
                outputCard.setCardElevation(4);
                outputCard.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
                LinearLayout outputLayout = new LinearLayout(this);
                outputLayout.setOrientation(LinearLayout.VERTICAL);
                outputLayout.setPadding(16, 16, 16, 16);
                TextView outputLabel = new TextView(this);
                outputLabel.setText("📊 OUTPUT:");
                outputLabel.setTextSize(14);
                outputLabel.setTextColor(Color.parseColor("#2E7D32"));
                outputLabel.setTypeface(null, android.graphics.Typeface.BOLD);
                outputLabel.setPadding(0, 0, 0, 8);
                outputLayout.addView(outputLabel);
                TextView outputText = new TextView(this);
                outputText.setText(output);
                outputText.setTextSize(13);
                outputText.setTypeface(android.graphics.Typeface.MONOSPACE);
                outputText.setTextColor(Color.parseColor("#1B5E20"));
                outputText.setBackgroundColor(Color.parseColor("#FFFFFF"));
                outputText.setPadding(12, 12, 12, 12);
                outputText.setLineSpacing(4, 1);
                outputLayout.addView(outputText);
                outputCard.addView(outputLayout);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 0, 0, 16);
                outputCard.setLayoutParams(params);
                contentLayout.addView(outputCard);
            }
        }
        if (parts.length == 1) {
            TextView regularText = new TextView(this);
            regularText.setText(content);
            regularText.setTextSize(16);
            regularText.setTextColor(Color.parseColor("#333333"));
            regularText.setLineSpacing(6, 1);
            contentLayout.addView(regularText);
        }
        if (contentContainer == null) {
            try {
                ViewGroup parentLayout = (ViewGroup) tvContent.getParent();
                if (parentLayout != null) {
                    int index = parentLayout.indexOfChild(tvContent);
                    parentLayout.removeView(tvContent);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                    contentLayout.setLayoutParams(params);
                    parentLayout.addView(contentLayout, index);
                    contentContainer = contentLayout;
                } else {
                    tvContent.setText(content);
                }
            } catch (Exception e) {
                tvContent.setText(content);
            }
        } else {
            while (contentLayout.getChildCount() > 0) {
                View child = contentLayout.getChildAt(0);
                contentLayout.removeViewAt(0);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
                child.setLayoutParams(params);
                contentContainer.addView(child);
            }
        }
    }
    private void navigateToPrevious() {
        if (currentTopicIndex > 0) {
            currentTopicIndex--;
            loadTopic(allTopics.get(currentTopicIndex));
            updateNavigationButtons();
        }
    }
    private void startTopicQuiz() {
        LearnActivity.LearnTopic topic = allTopics.get(currentTopicIndex);
        String topicName = topic.getTitle();
        String level = topic.getLevel();
        com.jenius.app.quiz.QuizDataHolder.getInstance().clear();
        java.util.List<com.jenius.app.quiz.Question> predefined = com.jenius.app.quiz.QuestionBank.getPredefinedQuestionsForLearnTopic(topicName);
        if (predefined != null && !predefined.isEmpty()) {
            com.jenius.app.quiz.QuizDataHolder.getInstance().setQuestions(predefined);
            Intent intent = new Intent(TopicDetailActivity.this, com.jenius.app.quiz.QuizActivity.class);
            intent.putExtra("topic", topicName);
            intent.putExtra("difficulty", level);
            intent.putExtra("numQuestions", predefined.size());
            intent.putExtra("fromLearnPage", true);
            startActivity(intent);
            return;
        }
        com.jenius.app.quiz.QuestionBank.generateQuestions(this, topicName, level, 5,
                questions -> {
                    com.jenius.app.quiz.QuizDataHolder.getInstance().setQuestions(questions);
                    Intent intent = new Intent(TopicDetailActivity.this, com.jenius.app.quiz.QuizActivity.class);
                    intent.putExtra("topic", topicName);
                    intent.putExtra("difficulty", level);
                    intent.putExtra("numQuestions", questions.size());
                    intent.putExtra("fromLearnPage", true);
                    startActivity(intent);
                });
    }
    private void navigateToNext() {
        if (currentTopicIndex < allTopics.size() - 1) {
            currentTopicIndex++;
            loadTopic(allTopics.get(currentTopicIndex));
            updateNavigationButtons();
        }
    }
    private void loadTopic(LearnActivity.LearnTopic topic) {
        TextView tvTopic = findViewById(R.id.tvTopic);
        TextView tvLevel = findViewById(R.id.tvLevel);
        tvTopic.setText(topic.getTitle());
        tvLevel.setText("Level: " + topic.getLevel());
        String content = topic.getContent();
        if (content != null) {
            content = content.replace("'''", " ")
                             .replace("**", " ")
                             .replace("```java", "")
                             .replace("```", "")
                             .trim();
        }
        displayContentWithCodeOutput(content);
    }
    private void updateNavigationButtons() {
        boolean isFirstPage = currentTopicIndex == 0;
        boolean isLastPage = currentTopicIndex == allTopics.size() - 1;
        if (isFirstPage) {
            btnPrevious.setVisibility(View.GONE);
            btnNext.setVisibility(View.VISIBLE);
            btnNext.setEnabled(true);
            btnNext.setAlpha(1.0f);
        }
        else if (isLastPage) {
            btnNext.setVisibility(View.GONE);
            btnPrevious.setVisibility(View.VISIBLE);
            btnPrevious.setEnabled(true);
            btnPrevious.setAlpha(1.0f);
        }
        else {
            btnPrevious.setVisibility(View.VISIBLE);
            btnNext.setVisibility(View.VISIBLE);
            btnPrevious.setEnabled(true);
            btnNext.setEnabled(true);
            btnPrevious.setAlpha(1.0f);
            btnNext.setAlpha(1.0f);
        }
    }
}
