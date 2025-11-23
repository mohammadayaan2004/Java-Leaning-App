package com.jenius.app.quiz;
import java.util.List;
public class ResultDataHolder {
    private static ResultDataHolder instance;
    private List<QuizActivity.QuestionResult> results;
    private ResultDataHolder() {}
    public static synchronized ResultDataHolder getInstance() {
        if (instance == null) {
            instance = new ResultDataHolder();
        }
        return instance;
    }
    public void setResults(List<QuizActivity.QuestionResult> results) {
        this.results = results;
    }
    public List<QuizActivity.QuestionResult> getResults() {
        return results;
    }
    public void clear() {
        results = null;
    }
}