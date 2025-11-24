package com.jenius.app.quiz;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.ArrayList;
import java.util.List;
import com.jenius.app.R;
public class QuizActivity extends AppCompatActivity {
    private TextView tvQuestion, tvProgress, tvScore, tvCodeSnippet, tvFeedback, tvExplanation;
    private RadioGroup radioGroup;
    private RadioButton option1, option2, option3, option4;
    private EditText etCodingAnswer;
    private Button btnSubmit, btnNext;
    private CardView cardFeedback;
    private ScrollView codeContainer;
    private List<Question> questionList;
    private List<QuestionResult> results;
    private int currentIndex = 0;
    private int score = 0;
    private String topic, difficulty;
    private boolean answerSubmitted = false;
    private boolean fromLearnPage = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        tvQuestion = findViewById(R.id.tvQuestion);
        tvProgress = findViewById(R.id.tvProgress);
        tvScore = findViewById(R.id.tvScore);
        tvCodeSnippet = findViewById(R.id.tvCodeSnippet);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvExplanation = findViewById(R.id.tvExplanation);
        radioGroup = findViewById(R.id.radioGroup);
        option1 = findViewById(R.id.option1);
        option2 = findViewById(R.id.option2);
        option3 = findViewById(R.id.option3);
        option4 = findViewById(R.id.option4);
        etCodingAnswer = findViewById(R.id.etCodingAnswer);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnNext = findViewById(R.id.btnNext);
        cardFeedback = findViewById(R.id.cardFeedback);
        codeContainer = findViewById(R.id.codeContainer);
        topic = getIntent().getStringExtra("topic");
        difficulty = getIntent().getStringExtra("difficulty");
        fromLearnPage = getIntent().getBooleanExtra("fromLearnPage", false);
        questionList = QuizDataHolder.getInstance().getQuestions();
        results = new ArrayList<>();
        if (questionList == null || questionList.isEmpty()) {
            finish();
            return;
        }
        updateScore();
        showQuestion();
        btnSubmit.setOnClickListener(v -> {
            if (!answerSubmitted) {
                checkAnswer();
            }
        });
        btnNext.setOnClickListener(v -> {
            answerSubmitted = false;
            currentIndex++;
            if (currentIndex < questionList.size()) {
                showQuestion();
            } else {
                Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
                intent.putExtra("score", score);
                intent.putExtra("total", questionList.size());
                intent.putExtra("topic", topic);
                intent.putExtra("difficulty", difficulty);
                intent.putExtra("fromLearnPage", fromLearnPage);
                ResultDataHolder.getInstance().setResults(results);
                startActivity(intent);
                finish();
            }
        });
    }
    private void showQuestion() {
        Question q = questionList.get(currentIndex);
        tvQuestion.setText(q.getQuestion());
        tvProgress.setText("Question " + (currentIndex + 1) + " / " + questionList.size());
        cardFeedback.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
        btnSubmit.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(true);
        if (q.isMCQ()) {
            radioGroup.setVisibility(View.VISIBLE);
            etCodingAnswer.setVisibility(View.GONE);
            codeContainer.setVisibility(View.GONE);
            String[] options = q.getOptions();
            option1.setText(options.length > 0 ? options[0] : "");
            option2.setText(options.length > 1 ? options[1] : "");
            option3.setText(options.length > 2 ? options[2] : "");
            option4.setText(options.length > 3 ? options[3] : "");
            radioGroup.clearCheck();
        } else {
            radioGroup.setVisibility(View.GONE);
            etCodingAnswer.setVisibility(View.VISIBLE);
            codeContainer.setVisibility(View.VISIBLE);
            String codeSnippet = q.getCodeSnippet();
            if (codeSnippet != null) {
                codeSnippet = codeSnippet.replace("'''", " ")
                        .replace("**", " ")
                        .replace("```java", "")
                        .replace("```", "")
                        .trim();
            }
            if (codeSnippet != null && !codeSnippet.isEmpty()) {
                tvCodeSnippet.setText(codeSnippet);
                etCodingAnswer.setText(codeSnippet);
            } else {
                tvCodeSnippet.setText("Write your code here");
                etCodingAnswer.setText("");
            }
        }
    }
    private void checkAnswer() {
        Question q = questionList.get(currentIndex);
        boolean isCorrect = false;
        String userAnswer = "";
        if (q.isMCQ()) {
            int selectedId = radioGroup.getCheckedRadioButtonId();
            if (selectedId == -1) {
                return;
            }
            RadioButton selected = findViewById(selectedId);
            userAnswer = selected.getText().toString().trim();
            String correctAnswer = q.getCorrectAnswer().trim();
            if (correctAnswer == null || correctAnswer.isEmpty()) {
                isCorrect = false;
            } else {
                String userNormalized = userAnswer.toLowerCase().replaceAll("\\s+", " ").trim();
                String correctNormalized = correctAnswer.toLowerCase().replaceAll("\\s+", " ").trim();
                userNormalized = userNormalized.replaceAll("[\\[\\]()]+$", "").trim();
                correctNormalized = correctNormalized.replaceAll("[\\[\\]()]+$", "").trim();
                userNormalized = userNormalized.replaceAll("^[a-z]\\.\\s*", "").trim();
                correctNormalized = correctNormalized.replaceAll("^[a-z]\\.\\s*", "").trim();
                isCorrect = userNormalized.equals(correctNormalized);
                if (!isCorrect) {
                    String[] options = q.getOptions();
                    if (options != null) {
                        for (String option : options) {
                            String optionNormalized = option.toLowerCase().replaceAll("\\s+", " ").trim();
                            optionNormalized = optionNormalized.replaceAll("[\\[\\]()]+$", "").trim();
                            optionNormalized = optionNormalized.replaceAll("^[a-z]\\.\\s*", "").trim();
                            if (optionNormalized.equals(correctNormalized)) {
                                if (userNormalized.equals(optionNormalized)) {
                                    isCorrect = true;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        } else {
            userAnswer = etCodingAnswer.getText().toString().trim();
            if (userAnswer.isEmpty()) {
                results.add(new QuestionResult(q, "", false));
                showFeedback(false, "You did not write any code. Please attempt the solution before submitting.");
                answerSubmitted = true;
                updateScore();
                return;
            }
            String codeSnippet = q.getCodeSnippet();
            if (codeSnippet != null && !codeSnippet.isEmpty()) {
                String normalizedSnippet = normalizeCodeAnswer(codeSnippet);
                String normalizedAnswer = normalizeCodeAnswer(userAnswer);
                if (normalizedAnswer.equals(normalizedSnippet)) {
                    results.add(new QuestionResult(q, userAnswer, false));
                    showFeedback(false, "You submitted the original code without modifications. Please write your solution. The answer should contain the required logic to solve: " + q.getQuestion());
                    answerSubmitted = true;
                    updateScore();
                    return;
                }
            }
            btnSubmit.setEnabled(false);
            btnSubmit.setText("Evaluating...");
            com.jenius.app.ai.GeminiService.getInstance(this).evaluateCode(q.getQuestion(), userAnswer,

                    new com.jenius.app.ai.GeminiService.GeminiResponseCallback() {
                        @Override
                        public void onSuccess(String response) {
                            boolean isCorrect = false;
                            String explanation = "Could not parse response.";
                            try {
                                String jsonStr = response.trim();
                                if (jsonStr.contains("```json")) {
                                    jsonStr = jsonStr.substring(jsonStr.indexOf("```json") + 7);
                                    if (jsonStr.contains("```")) {
                                        jsonStr = jsonStr.substring(0, jsonStr.indexOf("```"));
                                    }
                                } else if (jsonStr.contains("```")) {
                                    jsonStr = jsonStr.replace("```", "");
                                }
                                jsonStr = jsonStr.trim();
                                com.google.gson.JsonObject json = new com.google.gson.Gson().fromJson(jsonStr,
                                        com.google.gson.JsonObject.class);
                                if (json.has("isCorrect")) {
                                    isCorrect = json.get("isCorrect").getAsBoolean();
                                }
                                if (json.has("explanation")) {
                                    explanation = json.get("explanation").getAsString();
                                    explanation = explanation.replace("\\n", "\n")
                                            .replace("\\\"", "\"")
                                            .replace("\\'", "'")
                                            .trim();
                                }
                            } catch (Exception e) {
                                String lowerResponse = response.toLowerCase();
                                if (lowerResponse.contains("\"iscorrect\": true") || 
                                    lowerResponse.contains("\"iscorrect\":true")) {
                                    isCorrect = true;
                                } else if (lowerResponse.contains("\"iscorrect\": false") || 
                                           lowerResponse.contains("\"iscorrect\":false")) {
                                    isCorrect = false;
                                } else {
                                    isCorrect = lowerResponse.contains("correct") && 
                                               !lowerResponse.contains("incorrect");
                                }
                                if (response.contains("\"explanation\":")) {
                                    try {
                                        int expStart = response.indexOf("\"explanation\":") + 14;
                                        String expPart = response.substring(expStart).trim();
                                        if (expPart.startsWith("\"")) {
                                            expPart = expPart.substring(1);
                                            int expEnd = expPart.indexOf("\"");
                                            if (expEnd > 0) {
                                                explanation = expPart.substring(0, expEnd)
                                                        .replace("\\n", "\n")
                                                        .replace("\\\"", "\"")
                                                        .trim();
                                            }
                                        }
                                    } catch (Exception ex) {
                                        explanation = "Your solution was evaluated. " + 
                                                     (isCorrect ? "Good job!" : "Keep practicing!");
                                    }
                                } else {
                                    explanation = "Your solution was evaluated. " + 
                                                 (isCorrect ? "Good job!" : "Keep practicing!");
                                }
                            }
                            if (isCorrect) {
                                score++;
                            }
                            q.setExplanation(explanation);
                            results.add(new QuestionResult(q, etCodingAnswer.getText().toString().trim(), isCorrect));
                            showFeedback(isCorrect, explanation);
                            answerSubmitted = true;
                            updateScore();
                            btnSubmit.setEnabled(true);
                            btnSubmit.setText("Submit");
                        }
                        @Override
                        public void onFailure(String error) {
                            android.widget.Toast
                                    .makeText(QuizActivity.this, "Error: " + error, android.widget.Toast.LENGTH_SHORT)
                                    .show();
                            btnSubmit.setEnabled(true);
                            btnSubmit.setText("Submit");
                        }
                    });
            return;
        }
        results.add(new QuestionResult(q, userAnswer, isCorrect));
        if (isCorrect) {
            score++;
        }
        showFeedback(isCorrect, q.getExplanation());
        answerSubmitted = true;
        updateScore();
    }
    private void showFeedback(boolean isCorrect, String explanation) {
        cardFeedback.setVisibility(View.VISIBLE);
        btnSubmit.setVisibility(View.GONE);
        btnNext.setVisibility(View.VISIBLE);
        if (isCorrect) {
            tvFeedback.setText("✅ Correct!");
            tvFeedback.setTextColor(Color.parseColor("#4CAF50"));
            cardFeedback.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
        } else {
            tvFeedback.setText("❌ Incorrect");
            tvFeedback.setTextColor(Color.parseColor("#F44336"));
            cardFeedback.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
        }
        if (explanation != null) {
            explanation = explanation
                    .replace("```java", "")
                    .replace("```", "")
                    .replace("'''", " ")
                    .replace("**", "")
                    .replace("__", "")
                    .replace("*", "")
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .replace("\\'", "'")
                    .replaceAll("\\s+", " ")
                    .trim();
        }
        tvExplanation.setText(
                explanation != null && !explanation.isEmpty() ? "Explanation: " + explanation : "Keep practicing!");
    }
    private void updateScore() {
        tvScore.setText("Score: " + score);
    }
    private String normalizeCodeAnswer(String answer) {
        if (answer == null)
            return "";
        answer = answer.replaceAll("\\s+", " ");
        answer = answer.replace("'", "\"");
        answer = answer.trim();
        return answer.toLowerCase();
    }
    private String[] extractCodeParts(String code) {
        String[] parts = code.split("[;{}\\(\\)\\[\\]]+");
        java.util.List<String> significantParts = new java.util.ArrayList<>();
        for (String part : parts) {
            part = part.trim();
            if (part.length() > 5 && !part.isEmpty()) {
                significantParts.add(part.toLowerCase());
            }
        }
        return significantParts.toArray(new String[0]);
    }
    private boolean checkIfCorrectAnswerPresent(String userNormalized, String userEssentialNormalized,
            String correctNormalized) {
        if (correctNormalized == null || correctNormalized.isEmpty()) {
            return false;
        }
        if (userNormalized.equals(correctNormalized) || userEssentialNormalized.equals(correctNormalized)) {
            return true;
        }
        if (correctNormalized.length() < 30) {
            String wordBoundaryPattern = "\\b" + java.util.regex.Pattern.quote(correctNormalized) + "\\b";
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(wordBoundaryPattern);
            if (pattern.matcher(userNormalized).find() || pattern.matcher(userEssentialNormalized).find()) {
                return true;
            }
            return false;
        }
        if (correctNormalized.length() < 100) {
            String[] userStatements = userEssentialNormalized.split("[;\\n]");
            for (String statement : userStatements) {
                statement = normalizeCodeAnswer(statement.trim());
                if (statement.length() > 5) {
                    if (statement.equals(correctNormalized)) {
                        return true;
                    }
                    String escapedCorrect = java.util.regex.Pattern.quote(correctNormalized);
                    if (statement.matches(".*" + escapedCorrect + ".*")) {
                        if (statement.contains(" " + correctNormalized + " ") ||
                                statement.startsWith(correctNormalized + " ") ||
                                statement.endsWith(" " + correctNormalized) ||
                                statement.equals(correctNormalized)) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
        String[] correctParts = extractCodeParts(correctNormalized);
        String[] userParts = extractCodeParts(userNormalized);
        String[] userEssentialParts = extractCodeParts(userEssentialNormalized);
        if (correctParts.length == 0) {
            return userNormalized.contains(correctNormalized) || userEssentialNormalized.contains(correctNormalized);
        }
        int matchingParts = 0;
        for (String correctPart : correctParts) {
            if (correctPart.length() > 5) {
                boolean found = false;
                for (String userPart : userParts) {
                    if (userPart.equals(correctPart)) {
                        matchingParts++;
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    for (String essentialPart : userEssentialParts) {
                        if (essentialPart.equals(correctPart)) {
                            matchingParts++;
                            break;
                        }
                    }
                }
            }
        }
        return correctParts.length > 0 && (matchingParts * 100 / correctParts.length) >= 85;
    }
    private String findErrorToFix(String snippetNormalized, String correctNormalized) {
        java.util.regex.Pattern wordPattern = java.util.regex.Pattern.compile("\\b[a-zA-Z_][a-zA-Z0-9_]*\\b");
        java.util.regex.Matcher snippetMatcher = wordPattern.matcher(snippetNormalized);
        java.util.regex.Matcher correctMatcher = wordPattern.matcher(correctNormalized);
        java.util.Map<String, Integer> snippetWords = new java.util.HashMap<>();
        java.util.Set<String> correctWords = new java.util.HashSet<>();
        while (snippetMatcher.find()) {
            String word = snippetMatcher.group().toLowerCase();
            if (word.length() > 2 && !isJavaKeyword(word)) {
                snippetWords.put(word, snippetMatcher.start());
            }
        }
        while (correctMatcher.find()) {
            String word = correctMatcher.group().toLowerCase();
            if (word.length() > 2 && !isJavaKeyword(word)) {
                correctWords.add(word);
            }
        }
        String bestError = null;
        int bestErrorLength = 0;
        for (String snippetWord : snippetWords.keySet()) {
            if (!correctWords.contains(snippetWord)) {
                boolean isMisspelling = false;
                for (String correctWord : correctWords) {
                    if (Math.abs(snippetWord.length() - correctWord.length()) <= Math.max(2,
                            snippetWord.length() * 0.3)) {
                        int commonChars = 0;
                        int minLen = Math.min(snippetWord.length(), correctWord.length());
                        for (int i = 0; i < minLen; i++) {
                            if (snippetWord.charAt(i) == correctWord.charAt(i)) {
                                commonChars++;
                            }
                        }
                        if (commonChars >= minLen * 0.7) {
                            isMisspelling = true;
                            if (snippetWord.length() > bestErrorLength) {
                                bestError = snippetWord;
                                bestErrorLength = snippetWord.length();
                            }
                            break;
                        }
                    }
                }
                if (!isMisspelling && snippetWord.length() > bestErrorLength) {
                    bestError = snippetWord;
                    bestErrorLength = snippetWord.length();
                }
            }
        }
        return bestError;
    }
    private boolean isJavaKeyword(String word) {
        String[] keywords = { "public", "private", "protected", "static", "void", "class", "interface",
                "extends", "implements", "if", "else", "for", "while", "do", "switch",
                "case", "break", "continue", "return", "try", "catch", "finally", "throw",
                "throws", "new", "this", "super", "import", "package", "final", "abstract",
                "synchronized", "volatile", "transient", "native", "strictfp", "enum",
                "assert", "instanceof", "int", "long", "short", "byte", "char", "float",
                "double", "boolean", "string", "null", "true", "false" };
        for (String keyword : keywords) {
            if (keyword.equals(word)) {
                return true;
            }
        }
        return false;
    }
    private double calculateSimilarity(String str1, String str2) {
        if (str1 == null || str2 == null)
            return 0.0;
        if (str1.equals(str2))
            return 1.0;
        int maxLength = Math.max(str1.length(), str2.length());
        if (maxLength == 0)
            return 1.0;
        int matches = 0;
        int minLength = Math.min(str1.length(), str2.length());
        for (int i = 0; i < minLength; i++) {
            if (str1.charAt(i) == str2.charAt(i)) {
                matches++;
            }
        }
        return (double) matches / maxLength;
    }
    private String extractEssentialCode(String code) {
        if (code == null || code.isEmpty())
            return "";
        code = code.replaceAll("//.*", "");
        code = code.replaceAll("/\\*.*?\\*/", "");
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "(System\\.out\\.println[^;]*;|return[^;]*;|[a-zA-Z_][a-zA-Z0-9_]*\\s*=\\s*[^;]+;|" +
                        "[a-zA-Z_][a-zA-Z0-9_]*\\s*\\([^)]*\\)\\s*;)");
        java.util.regex.Matcher matcher = pattern.matcher(code);
        java.util.List<String> essentialLines = new java.util.ArrayList<>();
        while (matcher.find()) {
            String match = matcher.group().trim();
            if (match.length() > 3) {
                essentialLines.add(match);
            }
        }
        if (!essentialLines.isEmpty()) {
            return String.join(" ", essentialLines);
        }
        int mainIndex = code.toLowerCase().indexOf("public static void main");
        if (mainIndex != -1) {
            int braceStart = code.indexOf("{", mainIndex);
            if (braceStart != -1) {
                int braceEnd = code.lastIndexOf("}");
                if (braceEnd > braceStart) {
                    String mainContent = code.substring(braceStart + 1, braceEnd).trim();
                    mainContent = mainContent.replaceAll("\\{[^}]*\\}", "");
                    return mainContent;
                }
            }
        }
        return code;
    }
    public static class QuestionResult {
        Question question;
        String userAnswer;
        boolean isCorrect;
        public QuestionResult(Question question, String userAnswer, boolean isCorrect) {
            this.question = question;
            this.userAnswer = userAnswer;
            this.isCorrect = isCorrect;
        }
    }
}
//✔ User's chosen answer
//✔ Correct answer
//✔ Whether they were correct
//✔ Explanation
//✔ Topic + difficulty
//
//This class bundles all that information together.

//✔ User's chosen answer
//✔ Correct answer
//✔ Whether they were correct
//✔ Explanation
//✔ Topic + difficulty
//
//This class bundles all that information together.