package com.jenius.app.quiz;
public class Question {
    public static final int TYPE_MCQ = 0;
    public static final int TYPE_CODING = 1;
    private String question;
    private String[] options;
    private String correctAnswer;
    private String explanation;
    private int type;
    private String topic;
    private String difficulty;
    private String codeSnippet;
    public Question(String question, String[] options, String correctAnswer, String explanation, String topic, String difficulty) {
        this.question = question;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.type = TYPE_MCQ;
        this.topic = topic;
        this.difficulty = difficulty;
    }
    public Question(String question, String codeSnippet, String correctAnswer, String explanation, String topic, String difficulty, int type) {
        this.question = question;
        this.codeSnippet = codeSnippet;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.type = type;
        this.topic = topic;
        this.difficulty = difficulty;
        this.options = null;
    }
    public String getQuestion() { return question; }
    public String[] getOptions() { return options; }
    public String getCorrectAnswer() { return correctAnswer; }
    public String getExplanation() { return explanation; }
    public int getType() { return type; }
    public String getTopic() { return topic; }
    public String getDifficulty() { return difficulty; }
    public String getCodeSnippet() { return codeSnippet; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public boolean isMCQ() { return type == TYPE_MCQ; }
    public boolean isCoding() { return type == TYPE_CODING; }
}
//This page defines one model class named Question, which is used to store and manage quiz questions inside your app.