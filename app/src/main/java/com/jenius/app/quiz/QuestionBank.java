package com.jenius.app.quiz;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import com.jenius.app.ai.GeminiService;
public class QuestionBank {
    private static final Random random = new Random();
    public static void generateQuestions(Context context, String topic, String difficulty, 
                                        int numQuestions, QuestionGenerationCallback callback) {
        GeminiService geminiService = GeminiService.getInstance(context);
        String prompt = buildQuestionGenerationPrompt(topic, difficulty, numQuestions);
        geminiService.sendMessage(prompt, new GeminiService.GeminiResponseCallback() {
            @Override
            public void onSuccess(String response) {
                List<Question> questions = parseQuestionsFromResponse(response, topic, difficulty);
                if (questions.size() < numQuestions) {
                    generateAdditionalQuestions(context, topic, difficulty, 
                            numQuestions - questions.size(), questions, callback);
                } else {
                    Collections.shuffle(questions);
                    List<Question> finalQuestions = questions.subList(0, Math.min(numQuestions, questions.size()));
                    callback.onQuestionsGenerated(finalQuestions);
                }
            }
            @Override
            public void onFailure(String error) {
                List<Question> fallbackQuestions = getFallbackQuestions(topic, difficulty, numQuestions);
                callback.onQuestionsGenerated(fallbackQuestions);
            }
        });
    }
    private static String buildQuestionGenerationPrompt(String topic, String difficulty, int numQuestions) {
        return "You are a Java programming quiz generator. Generate exactly " + numQuestions + 
                " unique Java programming questions on the topic: '" + topic + 
                "' with difficulty level: " + difficulty + ".\n\n" +
                "IMPORTANT FORMATTING REQUIREMENTS:\n" +
                "1. Mix of Multiple Choice Questions (MCQ) and Coding Questions (about 60% MCQ, 40% Coding)\n" +
                "2. For each MCQ question, format as:\n" +
                "   TYPE: MCQ\n" +
                "   QUESTION: [question text]\n" +
                "   OPTIONS: [option1|option2|option3|option4]\n" +
                "   ANSWER: [exact text of correct option]\n" +
                "   EXPLANATION: [brief explanation]\n" +
                "   ---\n\n" +
                "3. For each Coding question, format as:\n" +
                "   TYPE: CODING\n" +
                "   QUESTION: [question description - what needs to be completed/fixed]\n" +
                "   CODE: [incomplete code snippet or code with error]\n" +
                "   ANSWER: [correct solution or key part of answer]\n" +
                "   EXPLANATION: [brief explanation]\n" +
                "   ---\n\n" +
                "4. Separate each question with exactly '---' on its own line\n" +
                "5. Make questions unique, practical, and appropriate for " + difficulty + " level\n" +
                "6. Ensure questions test understanding, not just memorization\n\n" +
                "Generate the questions now:";
    }
    private static List<Question> parseQuestionsFromResponse(String response, String topic, String difficulty) {
        List<Question> questions = new ArrayList<>();
        try {
            String[] questionBlocks = response.split("---");
            for (String block : questionBlocks) {
                if (block.trim().isEmpty()) continue;
                String type = extractField(block, "TYPE:");
                String questionText = extractField(block, "QUESTION:");
                String optionsStr = extractField(block, "OPTIONS:");
                String code = extractField(block, "CODE:");
                String answer = extractField(block, "ANSWER:");
                String explanation = extractField(block, "EXPLANATION:");
                if (questionText != null) questionText = questionText.replace("'''", " ").replace("**", " ").replace("```java", "").replace("```", "").trim();
                if (optionsStr != null) optionsStr = optionsStr.replace("'''", " ").replace("**", " ").replace("```java", "").replace("```", "").trim();
                if (code != null) code = code.replace("'''", " ").replace("**", " ").replace("```java", "").replace("```", "").trim();
                if (answer != null) answer = answer.replace("'''", " ").replace("**", " ").replace("```java", "").replace("```", "").trim();
                if (explanation != null) explanation = explanation.replace("'''", " ").replace("**", " ").replace("```java", "").replace("```", "").trim();
                if (questionText == null || answer == null) continue;
                if ("CODING".equalsIgnoreCase(type) || code != null) {
                    Question q = new Question(questionText, code != null ? code : "",
                            answer, explanation != null ? explanation : "", topic, difficulty, Question.TYPE_CODING);
                    questions.add(q);
                } else {
                    String[] options = optionsStr != null ? optionsStr.split("\\|") : new String[4];
                    if (options.length < 4) {
                        options = new String[]{"Option A", "Option B", "Option C", "Option D"};
                    }
                    Question q = new Question(questionText, options, answer, 
                            explanation != null ? explanation : "", topic, difficulty);
                    questions.add(q);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return questions;
    }
    private static String extractField(String text, String fieldName) {
        int start = text.indexOf(fieldName);
        if (start == -1) return null;
        start += fieldName.length();
        if ("CODE:".equals(fieldName)) {
            int endAnswer = text.indexOf("ANSWER:", start);
            int endExplanation = text.indexOf("EXPLANATION:", start);
            int endSeparator = text.indexOf("---", start);
            int end = text.length();
            if (endAnswer != -1) end = Math.min(end, endAnswer);
            if (endExplanation != -1) end = Math.min(end, endExplanation);
            if (endSeparator != -1) end = Math.min(end, endSeparator);
            return text.substring(start, end).trim();
        } else if ("ANSWER:".equals(fieldName)) {
            int endExplanation = text.indexOf("EXPLANATION:", start);
            int endSeparator = text.indexOf("---", start);
            int end = text.length();
            if (endExplanation != -1) end = Math.min(end, endExplanation);
            if (endSeparator != -1) end = Math.min(end, endSeparator);
            return text.substring(start, end).trim();
        } else {
            int endNewline = text.indexOf("\n", start);
            int endAnswer = text.indexOf("ANSWER:", start);
            int endCode = text.indexOf("CODE:", start);
            int endOptions = text.indexOf("OPTIONS:", start);
            int endExplanation = text.indexOf("EXPLANATION:", start);
            int endType = text.indexOf("TYPE:", start);
            int endQuestion = text.indexOf("QUESTION:", start);
            int end = text.length();
            if (endNewline != -1) {
                end = endNewline;
            }
            int[] markers = {endAnswer, endCode, endOptions, endExplanation, endType, endQuestion};
            for (int marker : markers) {
                if (marker != -1 && marker > start && marker < end) {
                    end = marker;
                }
            }
            return text.substring(start, end).trim();
        }
    }
    private static void generateAdditionalQuestions(Context context, String topic, String difficulty, 
                                                   int remaining, List<Question> existing, 
                                                   QuestionGenerationCallback callback) {
        if (remaining <= 0) {
            callback.onQuestionsGenerated(existing);
            return;
        }
        GeminiService geminiService = GeminiService.getInstance(context);
        String prompt = buildQuestionGenerationPrompt(topic, difficulty, remaining);
        geminiService.sendMessage(prompt, new GeminiService.GeminiResponseCallback() {
            @Override
            public void onSuccess(String response) {
                List<Question> newQuestions = parseQuestionsFromResponse(response, topic, difficulty);
                existing.addAll(newQuestions);
                Collections.shuffle(existing);
                callback.onQuestionsGenerated(existing);
            }
            @Override
            public void onFailure(String error) {
                List<Question> fallback = getFallbackQuestions(topic, difficulty, remaining);
                existing.addAll(fallback);
                callback.onQuestionsGenerated(existing);
            }
        });
    }
    private static List<Question> getFallbackQuestions(String topic, String difficulty, int numQuestions) {
        List<Question> questions = new ArrayList<>();
        if (topic.contains("Basics") || topic.contains("basics")) {
            questions.add(new Question(
                "What is the correct way to declare a variable in Java?",
                new String[]{"int x = 5;", "int x: 5;", "x = 5;", "variable x = 5;"},
                "int x = 5;",
                "In Java, variables are declared with type name = value;",
                topic, difficulty
            ));
            questions.add(new Question(
                "What is the output of: System.out.println(5 + 3 * 2);",
                new String[]{"16", "11", "13", "10"},
                "11",
                "Multiplication has higher precedence than addition: 3*2=6, then 5+6=11",
                topic, difficulty
            ));
        }
        if (topic.contains("OOP") || topic.contains("Object")) {
            questions.add(new Question(
                "What are the four pillars of OOP?",
                new String[]{"Abstraction, Encapsulation, Inheritance, Polymorphism", 
                           "Class, Object, Method, Variable",
                           "Public, Private, Protected, Default",
                           "String, Integer, Boolean, Array"},
                "Abstraction, Encapsulation, Inheritance, Polymorphism",
                "The four main principles of Object-Oriented Programming are Abstraction, Encapsulation, Inheritance, and Polymorphism.",
                topic, difficulty
            ));
        }
        if (topic.contains("Inheritance")) {
            questions.add(new Question(
                "Which keyword is used for inheritance in Java?",
                new String[]{"inherits", "extends", "implements", "super"},
                "extends",
                "The 'extends' keyword is used to create a child class that inherits from a parent class.",
                topic, difficulty
            ));
        }
        questions.add(new Question(
            "Complete the code to print 'Hello World':\npublic class Main {\n    public static void main(String[] args) {\n        // Your code here\n    }\n}",
            "public class Main {\n    public static void main(String[] args) {\n        // Your code here\n    }\n}",
            "System.out.println(\"Hello World\");",
            "Use System.out.println() to print to console in Java.",
            topic, difficulty, Question.TYPE_CODING
        ));
        Collections.shuffle(questions);
        return questions.subList(0, Math.min(numQuestions, questions.size()));
    }
    public static List<Question> getPredefinedQuestionsForLearnTopic(String learnTitle) {
        String t = learnTitle == null ? "" : learnTitle.toLowerCase();
        List<Question> qs = new ArrayList<>();
        if (t.contains("introduction to java") || t.contains("jvm") || t.contains("jdk") || t.contains("jre")) {
            qs.add(new Question(
                    "Which component actually executes Java bytecode?",
                    new String[]{"JDK", "JRE", "JVM", "Compiler"},
                    "JVM",
                    "JVM runs bytecode and makes Java platform-independent.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Which package provides tools like javac and javadoc?",
                    new String[]{"JVM", "JRE", "JDK", "SDK"},
                    "JDK",
                    "JDK is the development kit that contains compiler and tools.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "What does JRE include?",
                    new String[]{"Only JVM", "JVM + standard libraries", "Compiler + debugger", "Just libraries"},
                    "JVM + standard libraries",
                    "JRE contains JVM and core libraries required to run programs.",
                    learnTitle, "Beginner"));
        } else if (t.contains("variables") || t.contains("data types")) {
            qs.add(new Question(
                    "Select a valid declaration of a double:",
                    new String[]{"double salary = 5000;", "double salary: 5000;", "salary double = 5000;", "var double = 5000;"},
                    "double salary = 5000;",
                    "Type comes first, then the variable name and value.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Which is NOT a primitive type?",
                    new String[]{"int", "String", "boolean", "double"},
                    "String",
                    "String is a reference type.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "What is the size of an int in Java?",
                    new String[]{"8-bit", "16-bit", "32-bit", "64-bit"},
                    "32-bit",
                    "int is 32-bit.",
                    learnTitle, "Beginner"));
        } else if (t.contains("operators") || t.contains("expressions")) {
            qs.add(new Question(
                    "Result of 10 / 4 in Java (int division):",
                    new String[]{"2.5", "2", "3", "2.0"},
                    "2",
                    "Integer division truncates the decimal part.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Which operator checks equality of primitives?",
                    new String[]{"equals()", "==", "!=", ">="},
                    "==",
                    "Use == for primitive equality.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Logical AND in Java is:",
                    new String[]{"&", "&&", "||", "!"},
                    "&&",
                    "&& is the short-circuit AND operator.",
                    learnTitle, "Beginner"));
        } else if (t.contains("control flow") || t.contains("switch") || t.contains("loops")) {
            qs.add(new Question(
                    "Which loop guarantees at least one execution?",
                    new String[]{"for", "while", "do-while", "foreach"},
                    "do-while",
                    "do-while executes body first then checks condition.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Which switch statement label is used to handle unmatched cases?",
                    new String[]{"else", "default", "case *", "fallback"},
                    "default",
                    "default handles all cases not matched.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Fill the blank to print numbers 1..3:",
                    "for (int i = 1; i <= 3; i++) {\n    System.out.println(i);\n}",
                    "i <= 3",
                    "Condition must allow 1,2,3.",
                    learnTitle, "Beginner", Question.TYPE_CODING));
        } else if (t.contains("methods") || t.contains("functions")) {
            qs.add(new Question(
                    "Which keyword is used to define a method that belongs to the class, not instances?",
                    new String[]{"final", "static", "private", "abstract"},
                    "static",
                    "static methods can be called without creating an instance.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Return type of a method that does not return a value:",
                    new String[]{"none", "void", "null", "empty"},
                    "void",
                    "void indicates no return value.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Complete method to add two ints:",
                    "public static int add(int a, int b) {\n    // Your code here\n}",
                    "return a + b;",
                    "Use return to send result back.",
                    learnTitle, "Beginner", Question.TYPE_CODING));
        } else if (t.contains("arrays")) {
            qs.add(new Question(
                    "How do you access third element of int[] arr?",
                    new String[]{"arr(3)", "arr[3]", "arr[2]", "arr.get(2)"},
                    "arr[2]",
                    "Indexing starts at 0.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Which property returns array length?",
                    new String[]{"size()", "length", "count()", "len"},
                    "length",
                    "Arrays have 'length' field.",
                    learnTitle, "Beginner"));
            qs.add(new Question(
                    "Fill to loop through array names:",
                    "for (int i = 0; i < names.length; i++) {\n    System.out.println(names[i]);\n}",
                    "i < names.length",
                    "Use length for bounds.",
                    learnTitle, "Beginner", Question.TYPE_CODING));
        } else if (t.contains("classes") || t.contains("objects")) {
            qs.add(new Question(
                    "What initializes an object when it is created?",
                    new String[]{"method", "constructor", "field", "interface"},
                    "constructor",
                    "Constructor sets initial state.",
                    learnTitle, "Intermediate"));
            qs.add(new Question(
                    "Which keyword creates a new object?",
                    new String[]{"create", "new", "make", "init"},
                    "new",
                    "Use 'new' to instantiate classes.",
                    learnTitle, "Intermediate"));
            qs.add(new Question(
                    "Complete class to print brand:",
                    "class Car { String brand; void show(){  } }",
                    "System.out.println(brand);",
                    "Access instance field inside method.",
                    learnTitle, "Intermediate", Question.TYPE_CODING));
        } else if (t.contains("oop concepts") || t.contains("encapsulation") || t.contains("polymorphism") || t.contains("abstraction")) {
            qs.add(new Question(
                    "Which principle hides internal details and exposes public methods?",
                    new String[]{"Inheritance", "Encapsulation", "Polymorphism", "Abstraction"},
                    "Encapsulation",
                    "Encapsulation uses private fields with getters/setters.",
                    learnTitle, "Intermediate"));
            qs.add(new Question(
                    "Which allows multiple implementations of the same interface?",
                    new String[]{"Encapsulation", "Abstraction", "Polymorphism", "Inheritance"},
                    "Polymorphism",
                    "Polymorphism enables dynamic behavior.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("inheritance")) {
            qs.add(new Question(
                    "Which keyword refers to parent class methods/fields?",
                    new String[]{"this", "super", "base", "parent"},
                    "super",
                    "super refers to members of the superclass.",
                    learnTitle, "Intermediate"));
            qs.add(new Question(
                    "Choose correct class declaration: Dog that inherits Animal:",
                    new String[]{"class Dog inherit Animal", "class Dog extends Animal", "class Dog implements Animal", "class Dog super Animal"},
                    "class Dog extends Animal",
                    "Use 'extends' for class inheritance.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("polymorphism")) {
            qs.add(new Question(
                    "Method overloading involves:",
                    new String[]{"Same name, different parameters", "Different names, same parameters", "Same name, same parameters", "Different classes only"},
                    "Same name, different parameters",
                    "Overloading = same name different signatures.",
                    learnTitle, "Intermediate"));
            qs.add(new Question(
                    "Overriding requires:",
                    new String[]{"static method", "private method", "same signature in subclass", "final method"},
                    "same signature in subclass",
                    "Subclass provides new implementation.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("interfaces")) {
            qs.add(new Question(
                    "A class uses which keyword to follow an interface contract?",
                    new String[]{"extends", "implements", "uses", "follows"},
                    "implements",
                    "Classes implement interfaces.",
                    learnTitle, "Intermediate"));
            qs.add(new Question(
                    "Interface methods are by default:",
                    new String[]{"private", "protected", "abstract & public", "static"},
                    "abstract & public",
                    "Interface methods are implicitly public and abstract.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("abstract classes")) {
            qs.add(new Question(
                    "An abstract class can:",
                    new String[]{"be instantiated", "have abstract and concrete methods", "contain only interfaces", "be final"},
                    "have abstract and concrete methods",
                    "Abstract class may provide partial implementation.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("exception handling") || t.contains("try-catch")) {
            qs.add(new Question(
                    "Which block always executes?",
                    new String[]{"try", "catch", "finally", "throw"},
                    "finally",
                    "finally runs regardless of exceptions.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("collections framework")) {
            qs.add(new Question(
                    "Which interface allows duplicates and preserves order?",
                    new String[]{"Set", "Map", "List", "Queue"},
                    "List",
                    "List is ordered and allows duplicates.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("arraylist")) {
            qs.add(new Question(
                    "Which method returns number of elements in an ArrayList?",
                    new String[]{"length", "size()", "count()", "capacity()"},
                    "size()",
                    "size() returns element count.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("hashmap")) {
            qs.add(new Question(
                    "HashMap lookup is typically:",
                    new String[]{"O(n)", "O(log n)", "O(1) average", "O(n^2)"},
                    "O(1) average",
                    "Hashing gives constant-time average lookups.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("multithreading")) {
            qs.add(new Question(
                    "Which starts a thread?",
                    new String[]{"run()", "start()", "begin()", "execute()"},
                    "start()",
                    "start() calls run() on a new thread.",
                    learnTitle, "Intermediate"));
        } else if (t.contains("lambda expressions")) {
            qs.add(new Question(
                    "Which is a valid lambda?",
                    new String[]{"x -> x + 1", "lambda(x) x+1", "-> x+1", "(x) => x+1"},
                    "x -> x + 1",
                    "Java uses -> syntax.",
                    learnTitle, "Advanced"));
        } else if (t.contains("streams api") || t.contains("streams")) {
            qs.add(new Question(
                    "Which operation transforms each element?",
                    new String[]{"filter", "map", "reduce", "forEach"},
                    "map",
                    "map applies a function to each element.",
                    learnTitle, "Advanced"));
        } else if (t.contains("generics")) {
            qs.add(new Question(
                    "Generic class declaration looks like:",
                    new String[]{"class Box<T>", "class Box<>T", "class<T> Box", "generic Box<T>"},
                    "class Box<T>",
                    "Type parameter T is declared after class name.",
                    learnTitle, "Advanced"));
        } else if (t.contains("design patterns")) {
            qs.add(new Question(
                    "Singleton ensures:",
                    new String[]{"Multiple instances", "No instances", "Exactly one instance", "Thread safety only"},
                    "Exactly one instance",
                    "Singleton pattern restricts class to a single instance.",
                    learnTitle, "Advanced"));
        }
        return qs;
    }
    public interface QuestionGenerationCallback {
        void onQuestionsGenerated(List<Question> questions);
    }
}
//| Function                              | Purpose                                      |
//| ------------------------------------- | -------------------------------------------- |
//| `generateQuestions`                   | Generate questions using Gemini AI        main     |
//| `buildQuestionGenerationPrompt`       | Build instructions for AI                    |
//| `parseQuestionsFromResponse`          | Convert AI text → Question objects           |
//| `extractField`                        | Get specific structured values from text     |
//| `generateAdditionalQuestions`         | Get remaining questions if AI gives fewer    |
//| `getFallbackQuestions`                | Use default questions when AI fails          |
//| `getPredefinedQuestionsForLearnTopic` | Use predefined questions for learning topics |
//| `QuestionGenerationCallback`          | Return results back to the UI                |