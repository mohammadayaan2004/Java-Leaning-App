package com.jenius.app.ai;
import android.content.Context;
import android.os.AsyncTask;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class GeminiService {
    private static GeminiService instance;
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final String API_KEY = "AIzaSyBkuyjEclpnTu3aZW9zVctCOlCnmNkVYBo";
    private static final String SYSTEM_PROMPT = "You are an expert Java programming assistant. " +
            "Provide SHORT, CONCISE, and MEANINGFUL answers in 3-5 lines maximum. " +
            "Focus on key points only. Use bullet points when helpful. " +
            "For code examples, show minimal working code with brief comments. " +
            "Format code with ```java. Be direct and to the point.";
    private final List<Message> conversationHistory = new ArrayList<>();
    private final OkHttpClient client = new OkHttpClient();
    public interface GeminiResponseCallback {
        void onSuccess(String response);
        void onFailure(String error);
    }
    public static synchronized GeminiService getInstance(Context context) {
        if (instance == null) {
            instance = new GeminiService();
        }
        return instance;
    }
    private GeminiService() {
        conversationHistory.add(new Message("user", SYSTEM_PROMPT));
    }
    public void sendMessage(String userMessage, GeminiResponseCallback callback) {
        if (API_KEY.equals("YOUR_GEMINI_API_KEY_HERE")) {
            getMockResponse(userMessage, callback);
            return;
        }
        new AsyncTask<Void, Void, String>() {
            @Override
            protected String doInBackground(Void... voids) {
                try {
                    conversationHistory.add(new Message("user", userMessage));
                    JsonObject requestBody = new JsonObject();
                    JsonArray contents = new JsonArray();
                    int startIndex = Math.max(0, conversationHistory.size() - 10);
                    for (int i = startIndex; i < conversationHistory.size(); i++) {
                        Message msg = conversationHistory.get(i);
                        JsonObject content = new JsonObject();
                        JsonArray parts = new JsonArray();
                        JsonObject part = new JsonObject();
                        part.addProperty("text", msg.text);
                        parts.add(part);
                        content.add("parts", parts);
                        content.addProperty("role", msg.role);
                        contents.add(content);
                    }
                    requestBody.add("contents", contents);
                    RequestBody body = RequestBody.create(requestBody.toString(), JSON);
                    Request request = new Request.Builder()
                            .url(GEMINI_API_URL + "?key=" + API_KEY)
                            .post(body)
                            .addHeader("Content-Type", "application/json")
                            .build();
                    Response response = client.newCall(request).execute();
                    String responseBody = response.body().string();
                    if (response.isSuccessful()) {
                        Gson gson = new Gson();
                        JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                        JsonArray candidates = jsonResponse.getAsJsonArray("candidates");
                        if (candidates != null && candidates.size() > 0) {
                            JsonObject candidate = candidates.get(0).getAsJsonObject();
                            JsonObject content = candidate.getAsJsonObject("content");
                            JsonArray parts = content.getAsJsonArray("parts");
                            if (parts != null && parts.size() > 0) {
                                String resultText = parts.get(0).getAsJsonObject().get("text").getAsString();
                                resultText = resultText.replace("'''", " ")
                                        .replace("**", " ")
                                        .replace("```java", "")
                                        .replace("```", "")
                                        .trim();
                                conversationHistory.add(new Message("model", resultText));
                                if (conversationHistory.size() > 20) {
                                    conversationHistory.subList(0, conversationHistory.size() - 15).clear();
                                }
                                return resultText;
                            }
                        }
                        return "No response from AI";
                    } else {
                        if (response.code() == 429) {
                            return "QUOTA_EXCEEDED";
                        } else if (response.code() == 403) {
                            return "Error: API Key Invalid or Gemini API not enabled. Please check your API key at https://makersuite.google.com/app/apikey";
                        } else if (response.code() == 401) {
                            return "Error: Authentication failed. Please verify your API key.";
                        }
                        return "Error: " + response.code() + " - " + responseBody;
                    }
                } catch (Exception e) {
                    return "Error: " + e.getMessage();
                }
            }
            @Override
            protected void onPostExecute(String result) {
                if (result != null && !result.startsWith("Error")) {
                    if (result.equals("QUOTA_EXCEEDED")) {
                        callback.onSuccess("⚠️ API Quota Exceeded. Using offline mode.\n\n" + 
                            "Get more quota at: https://makersuite.google.com/app/apikey");
                    } else {
                        callback.onSuccess(result);
                    }
                } else {
                    callback.onSuccess("⚠️ API Error: " + (result != null ? result : "Unknown error") + 
                        "\n\nUsing offline mode. Check your API key and internet connection.");
                }
            }
        }.execute();
    }
    private void getMockResponse(String userMessage, GeminiResponseCallback callback) {
        new AsyncTask<Void, Void, String>() {
            @Override
            protected String doInBackground(Void... voids) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                String lowerMessage = userMessage.toLowerCase();
                if (lowerMessage.contains("debug") || lowerMessage.contains("error")) {
                    return "I can help you debug your Java code! Please share the code snippet and the error message you're encountering. "
                            +
                            "Common debugging steps include:\n\n" +
                            "1. Check for syntax errors\n" +
                            "2. Verify variable declarations\n" +
                            "3. Check method signatures\n" +
                            "4. Review exception stack traces\n\n" +
                            "Share your code and I'll help identify the issue!";
                } else if (lowerMessage.contains("complete") || lowerMessage.contains("finish")) {
                    return "I can help you complete your Java code! Please share the incomplete code snippet and describe what you're trying to achieve. "
                            +
                            "I'll help you finish the implementation with proper Java syntax and best practices.";
                }else {
                    return "I'm here to help with Java programming! I can assist with:\n\n" +
                            "• Solving Java programming questions\n" +
                            "• Debugging code\n" +
                            "• Completing code snippets\n" +
                            "• Explaining Java concepts\n" +
                            "• LeetCode and GFG problem solutions\n\n" +
                            "To enable full AI features, check your Gemini API quota at: https://console.cloud.google.com";
                }
            }
            @Override
            protected void onPostExecute(String result) {
                callback.onSuccess(result);
            }
        }.execute();
    }
    public void evaluateCode(String question, String userCode, GeminiResponseCallback callback) {
        if (API_KEY.equals("YOUR_GEMINI_API_KEY_HERE")) {
            callback.onSuccess(
                    "{\"isCorrect\": true, \"explanation\": \"Mock Evaluation: Correct! (Mocked response)\"}");
            return;
        }
        String systemInstruction = "You are a strict Java code evaluator for quiz questions. " +
                "IMPORTANT RULES:\n" +
                "1. Output ONLY valid JSON - NO markdown, NO code blocks, NO extra text\n" +
                "2. Structure MUST be: {\"isCorrect\": true/false, \"explanation\": \"your message\"}\n" +
                "3. Keep explanation concise (2-3 sentences max)\n" +
                "4. For INCORRECT answers, ALWAYS explain: What is wrong? What should be corrected? What is the expected answer?\n" +
                "5. For CORRECT answers, confirm what the user did right\n" +
                "6. Do NOT include JSON formatting in explanation text\n" +
                "7. If code is empty, return: {\"isCorrect\": false, \"explanation\": \"No code provided\"}\n" +
                "8. Compare user's answer with the question requirements and expected solution";
        String prompt = systemInstruction + "\n\n" +
                "Question: " + question + "\n" +
                "User Code:\n" + (userCode == null || userCode.trim().isEmpty() ? "(NO CODE PROVIDED)" : userCode) +
                "\n\nEvaluate and respond with JSON only.";
        sendMessage(prompt, callback);
    }
    public void clearHistory() {
        conversationHistory.clear();
        conversationHistory.add(new Message("user", SYSTEM_PROMPT));
    }
    private static class Message {
        String role;
        String text;
        Message(String role, String text) {
            this.role = role;
            this.text = text;
        }
    }
}
