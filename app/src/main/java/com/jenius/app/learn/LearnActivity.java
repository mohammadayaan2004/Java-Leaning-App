package com.jenius.app.learn;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import com.jenius.app.R;
public class LearnActivity extends AppCompatActivity {
        private ListView listViewTopics;
        private List<LearnTopic> topics;
        @Override
        protected void onCreate(Bundle savedInstanceState) {
                super.onCreate(savedInstanceState);
                setContentView(R.layout.activity_learn);
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                        getWindow().getDecorView().setSystemUiVisibility(
                                        android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                                        | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
                }
                listViewTopics = findViewById(R.id.listViewTopics);
                topics = LearnActivity.createTopicsList();
                TextView tvLearnJava = findViewById(R.id.tvLearnJava);
                android.text.SpannableString spannable = new android.text.SpannableString("📚 Learn Java");
                spannable.setSpan(new android.text.style.ForegroundColorSpan(0xFFE91E63), 0, 2,
                                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new android.text.style.ForegroundColorSpan(0xFF3D0C5F), 3, 8,
                                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new android.text.style.ForegroundColorSpan(0xFF2196F3), 9, 13,
                                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                spannable.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0,
                                spannable.length(), android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                tvLearnJava.setText(spannable);
                ArrayAdapter<LearnTopic> adapter = new ArrayAdapter<LearnTopic>(this, 0, topics) {
                        @Override
                        public android.view.View getView(int position, android.view.View convertView,
                                        android.view.ViewGroup parent) {
                                android.view.View view = convertView;
                                if (view == null) {
                                        view = getLayoutInflater().inflate(R.layout.item_learn_topic, parent, false);
                                }
                                LearnTopic topic = topics.get(position);
                                TextView title = view.findViewById(R.id.tvItemTitle);
                                TextView subtitle = view.findViewById(R.id.tvItemSubtitle);
                                String indexTitle = (position + 1) + ". " + topic.getTitle().replaceFirst("^\\d+\\.\\s*", "");
                                title.setText(indexTitle);
                                title.setTextSize(18);
                                title.setTextColor(getResources().getColor(android.R.color.black));
                                subtitle.setText(topic.getDescription() + " • " + topic.getLevel());
                                subtitle.setTextSize(13);
                                subtitle.setTextColor(0xFF616161);
                                return view;
                        }
                };
                listViewTopics.setAdapter(adapter);
                listViewTopics.setOnItemClickListener((parent, view, position, id) -> {
                        LearnTopic topic = topics.get(position);
                        Intent intent = new Intent(LearnActivity.this, TopicDetailActivity.class);
                        intent.putExtra("topic", topic.getTitle());
                        String content = topic.getContent();
                        if (content != null) {
                                content = content.replace("'''", " ")
                                                .replace("**", " ")
                                                .replace("```java", "")
                                                .replace("```", "")
                                                .trim();
                        }
                        intent.putExtra("content", content);
                        intent.putExtra("level", topic.getLevel());
                        startActivity(intent);
                });
        }
        public static List<LearnTopic> createTopicsList() {
                List<LearnTopic> topics = new ArrayList<>();
                topics.add(new LearnTopic("1. Introduction to Java",
                                "What is Java, JVM, JDK, JRE", "Beginner",
                                "Java is a high-level, object-oriented programming language developed by Sun Microsystems.\n\n"
                                                +
                                                "KEY COMPONENTS:\n" +
                                                "• JVM (Java Virtual Machine): Executes Java bytecode, makes Java platform-independent\n"
                                                +
                                                "• JDK (Java Development Kit): Complete development environment with compiler, debugger, and tools\n"
                                                +
                                                "• JRE (Java Runtime Environment): Contains JVM and libraries needed to run Java applications\n\n"
                                                +
                                                "EXAMPLE - Your First Java Program:\n\n" +
                                                "public class HelloWorld {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        System.out.println(\"Hello, World!\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Hello, World!\n\n" +
                                                "BENEFITS:\n" +
                                                "• Platform-independent: Write once, run anywhere\n" +
                                                "• Object-oriented: Promotes code reusability\n" +
                                                "• Secure: Built-in security features\n" +
                                                "• Robust: Strong memory management and exception handling"));
                topics.add(new LearnTopic("2. Variables & Data Types",
                                "int, String, boolean, double, etc.", "Beginner",
                                "Variables are containers that store data values in Java.\n\n" +
                                                "PRIMITIVE DATA TYPES:\n" +
                                                "• byte: 8-bit integer (-128 to 127)\n" +
                                                "• short: 16-bit integer (-32,768 to 32,767)\n" +
                                                "• int: 32-bit integer (most common)\n" +
                                                "• long: 64-bit integer\n" +
                                                "• float: 32-bit floating point\n" +
                                                "• double: 64-bit floating point (most common)\n" +
                                                "• char: Single character\n" +
                                                "• boolean: true or false\n\n" +
                                                "REFERENCE DATA TYPES:\n" +
                                                "• String: Sequence of characters\n" +
                                                "• Arrays: Collection of elements\n" +
                                                "• Objects: Instances of classes\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "public class DataTypes {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        int age = 25;\n" +
                                                "        double salary = 50000.50;\n" +
                                                "        char grade = 'A';\n" +
                                                "        boolean isActive = true;\n" +
                                                "        String name = \"John Doe\";\n" +
                                                "        \n" +
                                                "        System.out.println(\"Name: \" + name);\n" +
                                                "        System.out.println(\"Age: \" + age);\n" +
                                                "        System.out.println(\"Salary: \" + salary);\n" +
                                                "        System.out.println(\"Grade: \" + grade);\n" +
                                                "        System.out.println(\"Active: \" + isActive);\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Name: John Doe\n" +
                                                "Age: 25\n" +
                                                "Salary: 50000.5\n" +
                                                "Grade: A\n" +
                                                "Active: true"));
                topics.add(new LearnTopic("3. Operators & Expressions",
                                "Arithmetic, comparison, logical operators", "Beginner",
                                "Operators perform operations on variables and values.\n\n" +
                                                "ARITHMETIC OPERATORS:\n" +
                                                "• + Addition\n" +
                                                "• - Subtraction\n" +
                                                "• * Multiplication\n" +
                                                "• / Division\n" +
                                                "• % Modulus (remainder)\n\n" +
                                                "COMPARISON OPERATORS:\n" +
                                                "• == Equal to\n" +
                                                "• != Not equal to\n" +
                                                "• < Less than\n" +
                                                "• > Greater than\n" +
                                                "• <= Less than or equal\n" +
                                                "• >= Greater than or equal\n\n" +
                                                "LOGICAL OPERATORS:\n" +
                                                "• && AND\n" +
                                                "• || OR\n" +
                                                "• ! NOT\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "public class Operators {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        int a = 10, b = 5;\n" +
                                                "        \n" +
                                                "        System.out.println(\"a + b = \" + (a + b));\n" +
                                                "        System.out.println(\"a - b = \" + (a - b));\n" +
                                                "        System.out.println(\"a * b = \" + (a * b));\n" +
                                                "        System.out.println(\"a / b = \" + (a / b));\n" +
                                                "        System.out.println(\"a % b = \" + (a % b));\n" +
                                                "        System.out.println(\"a > b: \" + (a > b));\n" +
                                                "        System.out.println(\"a == b: \" + (a == b));\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "a + b = 15\n" +
                                                "a - b = 5\n" +
                                                "a * b = 50\n" +
                                                "a / b = 2\n" +
                                                "a % b = 0\n" +
                                                "a > b: true\n" +
                                                "a == b: false"));
                topics.add(new LearnTopic("4. Control Flow",
                                "if-else, switch, loops (for, while)", "Beginner",
                                "Control flow statements determine the order of execution in your program.\n\n" +
                                                "CONDITIONAL STATEMENTS:\n" +
                                                "• if-else: Execute code based on condition\n" +
                                                "• switch: Multiple choice selection\n\n" +
                                                "LOOP STATEMENTS:\n" +
                                                "• for: Execute code a fixed number of times\n" +
                                                "• while: Execute while condition is true\n" +
                                                "• do-while: Execute at least once, then check condition\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "public class ControlFlow {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        int score = 85;\n" +
                                                "        \n" +
                                                "        if (score >= 90) {\n" +
                                                "            System.out.println(\"Grade: A\");\n" +
                                                "        } else if (score >= 80) {\n" +
                                                "            System.out.println(\"Grade: B\");\n" +
                                                "        } else {\n" +
                                                "            System.out.println(\"Grade: C\");\n" +
                                                "        }\n" +
                                                "        \n" +
                                                "        for (int i = 1; i <= 5; i++) {\n" +
                                                "            System.out.println(\"Count: \" + i);\n" +
                                                "        }\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Grade: B\n" +
                                                "Count: 1\n" +
                                                "Count: 2\n" +
                                                "Count: 3\n" +
                                                "Count: 4\n" +
                                                "Count: 5"));
                topics.add(new LearnTopic("5. Methods & Functions",
                                "Creating and calling methods", "Beginner",
                                "Methods are blocks of code that perform specific tasks and can be reused.\n\n" +
                                                "METHOD COMPONENTS:\n" +
                                                "• Access modifier: public, private, protected\n" +
                                                "• Return type: void, int, String, etc.\n" +
                                                "• Method name: Identifier for the method\n" +
                                                "• Parameters: Input values (optional)\n" +
                                                "• Method body: Code to execute\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "public class Methods {\n" +
                                                "    public static int add(int a, int b) {\n" +
                                                "        return a + b;\n" +
                                                "    }\n" +
                                                "    \n" +
                                                "    public static void greet(String name) {\n" +
                                                "        System.out.println(\"Hello, \" + name + \"!\");\n" +
                                                "    }\n" +
                                                "    \n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        int sum = add(10, 20);\n" +
                                                "        System.out.println(\"Sum: \" + sum);\n" +
                                                "        greet(\"Java Learner\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Sum: 30\n" +
                                                "Hello, Java Learner!"));
                topics.add(new LearnTopic("6. Arrays",
                                "Single and multi-dimensional arrays", "Beginner",
                                "Arrays store multiple values of the same data type in a fixed-size structure.\n\n" +
                                                "KEY CHARACTERISTICS:\n" +
                                                "• Index starts at 0\n" +
                                                "• Fixed size once created\n" +
                                                "• All elements must be same type\n" +
                                                "• Access elements using index\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "public class Arrays {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        int[] numbers = {1, 2, 3, 4, 5};\n" +
                                                "        String[] names = {\"Java\", \"Python\", \"C++\"};\n" +
                                                "        \n" +
                                                "        System.out.println(\"First number: \" + numbers[0]);\n" +
                                                "        System.out.println(\"Array length: \" + numbers.length);\n" +
                                                "        \n" +
                                                "        for (int i = 0; i < names.length; i++) {\n" +
                                                "            System.out.println(\"Language \" + (i+1) + \": \" + names[i]);\n"
                                                +
                                                "        }\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "First number: 1\n" +
                                                "Array length: 5\n" +
                                                "Language 1: Java\n" +
                                                "Language 2: Python\n" +
                                                "Language 3: C++"));
                topics.add(new LearnTopic("7. Classes & Objects",
                                "Creating classes and instantiating objects", "Intermediate",
                                "Classes are blueprints for creating objects. Objects are instances of classes.\n\n" +
                                                "KEY CONCEPTS:\n" +
                                                "• Class: Template that defines properties and behaviors\n" +
                                                "• Object: Instance of a class\n" +
                                                "• Constructor: Special method to initialize objects\n" +
                                                "• Instance variables: Properties of objects\n" +
                                                "• Methods: Behaviors of objects\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "class Car {\n" +
                                                "    String color;\n" +
                                                "    String brand;\n" +
                                                "    \n" +
                                                "    void start() {\n" +
                                                "        System.out.println(brand + \" car started!\");\n" +
                                                "    }\n" +
                                                "    \n" +
                                                "    void displayInfo() {\n" +
                                                "        System.out.println(\"Brand: \" + brand + \", Color: \" + color);\n"
                                                +
                                                "    }\n" +
                                                "}\n\n" +
                                                "public class ClassesObjects {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        Car myCar = new Car();\n" +
                                                "        myCar.brand = \"Toyota\";\n" +
                                                "        myCar.color = \"Red\";\n" +
                                                "        myCar.displayInfo();\n" +
                                                "        myCar.start();\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Brand: Toyota, Color: Red\n" +
                                                "Toyota car started!"));
                topics.add(new LearnTopic("8. OOP Concepts",
                                "Four pillars: Encapsulation, Inheritance, Polymorphism, Abstraction", "Intermediate",
                                "Object-Oriented Programming has four fundamental principles.\n\n" +
                                                "1. ENCAPSULATION:\n" +
                                                "   Hides internal details and exposes only necessary methods.\n\n" +
                                                "2. INHERITANCE:\n" +
                                                "   Allows classes to inherit properties and methods from parent classes.\n\n"
                                                +
                                                "3. POLYMORPHISM:\n" +
                                                "   Same interface can have different implementations.\n\n" +
                                                "4. ABSTRACTION:\n" +
                                                "   Hides complexity and shows only essential features.\n\n" +
                                                "BENEFITS:\n" +
                                                "• Code reusability\n" +
                                                "• Better organization\n" +
                                                "• Easier maintenance\n" +
                                                "• Modular design"));
                topics.add(new LearnTopic("9. Inheritance",
                                "extends keyword, super keyword", "Intermediate",
                                "Inheritance allows a class to inherit properties and methods from another class.\n\n" +
                                                "KEYWORDS:\n" +
                                                "• extends: Creates parent-child relationship\n" +
                                                "• super: Refers to parent class\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "class Animal {\n" +
                                                "    String name;\n" +
                                                "    \n" +
                                                "    void eat() {\n" +
                                                "        System.out.println(name + \" is eating\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "class Dog extends Animal {\n" +
                                                "    void bark() {\n" +
                                                "        System.out.println(name + \" is barking\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "public class Inheritance {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        Dog myDog = new Dog();\n" +
                                                "        myDog.name = \"Buddy\";\n" +
                                                "        myDog.eat();\n" +
                                                "        myDog.bark();\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Buddy is eating\n" +
                                                "Buddy is barking"));
                topics.add(new LearnTopic("10. Polymorphism",
                                "Method overriding and overloading", "Intermediate",
                                "Polymorphism allows objects of different types to be accessed through the same interface.\n\n"
                                                +
                                                "TYPES:\n" +
                                                "• Method Overriding: Same method name, different implementation in child class\n"
                                                +
                                                "• Method Overloading: Same method name, different parameters\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "class Animal {\n" +
                                                "    void sound() {\n" +
                                                "        System.out.println(\"Animal makes sound\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "class Dog extends Animal {\n" +
                                                "    void sound() {\n" +
                                                "        System.out.println(\"Dog barks\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "public class Polymorphism {\n" +
                                                "    static void print(int x) {\n" +
                                                "        System.out.println(\"Integer: \" + x);\n" +
                                                "    }\n" +
                                                "    \n" +
                                                "    static void print(String s) {\n" +
                                                "        System.out.println(\"String: \" + s);\n" +
                                                "    }\n" +
                                                "    \n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        Animal a = new Dog();\n" +
                                                "        a.sound();\n" +
                                                "        print(10);\n" +
                                                "        print(\"Hello\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Dog barks\n" +
                                                "Integer: 10\n" +
                                                "String: Hello"));
                topics.add(new LearnTopic("11. Interfaces",
                                "implements keyword, multiple interfaces", "Intermediate",
                                "Interfaces define contracts that classes must implement. A class can implement multiple interfaces.\n\n"
                                                +
                                                "KEY FEATURES:\n" +
                                                "• All methods are abstract by default\n" +
                                                "• Cannot be instantiated\n" +
                                                "• Supports multiple inheritance\n" +
                                                "• All fields are public, static, and final\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "interface Drawable {\n" +
                                                "    void draw();\n" +
                                                "}\n\n" +
                                                "interface Colorable {\n" +
                                                "    void setColor(String color);\n" +
                                                "}\n\n" +
                                                "class Circle implements Drawable, Colorable {\n" +
                                                "    String color;\n" +
                                                "    \n" +
                                                "    public void draw() {\n" +
                                                "        System.out.println(\"Drawing a \" + color + \" circle\");\n" +
                                                "    }\n" +
                                                "    \n" +
                                                "    public void setColor(String color) {\n" +
                                                "        this.color = color;\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "public class Interfaces {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        Circle c = new Circle();\n" +
                                                "        c.setColor(\"Red\");\n" +
                                                "        c.draw();\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Drawing a Red circle"));
                topics.add(new LearnTopic("12. Abstract Classes",
                                "abstract keyword, partial implementation", "Intermediate",
                                "Abstract classes cannot be instantiated and can contain both abstract and concrete methods.\n\n"
                                                +
                                                "KEY FEATURES:\n" +
                                                "• Can have abstract methods (no body)\n" +
                                                "• Can have concrete methods (with body)\n" +
                                                "• Must be extended by child classes\n" +
                                                "• Cannot be instantiated directly\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "abstract class Shape {\n" +
                                                "    String color;\n" +
                                                "    \n" +
                                                "    abstract void draw();\n" +
                                                "    \n" +
                                                "    void display() {\n" +
                                                "        System.out.println(\"This is a \" + color + \" shape\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "class Rectangle extends Shape {\n" +
                                                "    void draw() {\n" +
                                                "        System.out.println(\"Drawing a rectangle\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "public class AbstractClass {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        Rectangle r = new Rectangle();\n" +
                                                "        r.color = \"Blue\";\n" +
                                                "        r.display();\n" +
                                                "        r.draw();\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "This is a Blue shape\n" +
                                                "Drawing a rectangle"));
                topics.add(new LearnTopic("13. Exception Handling",
                                "try-catch, finally, throw, throws", "Intermediate",
                                "Exception handling allows programs to handle errors gracefully without crashing.\n\n" +
                                                "KEYWORDS:\n" +
                                                "• try: Block of code to monitor for errors\n" +
                                                "• catch: Handles specific exceptions\n" +
                                                "• finally: Always executes regardless of exceptions\n" +
                                                "• throw: Manually throw an exception\n" +
                                                "• throws: Declares exceptions a method might throw\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "public class ExceptionHandling {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        try {\n" +
                                                "            int result = 10 / 0;\n" +
                                                "        } catch (ArithmeticException e) {\n" +
                                                "            System.out.println(\"Error: \" + e.getMessage());\n" +
                                                "        } finally {\n" +
                                                "            System.out.println(\"Finally block executed\");\n" +
                                                "        }\n" +
                                                "        \n" +
                                                "        System.out.println(\"Program continues...\");\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Error: / by zero\n" +
                                                "Finally block executed\n" +
                                                "Program continues..."));
                topics.add(new LearnTopic("14. Collections Framework",
                                "List, Set, Map interfaces", "Intermediate",
                                "Collections Framework provides classes and interfaces to store and manipulate groups of objects.\n\n"
                                                +
                                                "MAIN INTERFACES:\n" +
                                                "• List: Ordered collection, allows duplicates (ArrayList, LinkedList)\n"
                                                +
                                                "• Set: No duplicates (HashSet, TreeSet)\n" +
                                                "• Map: Key-value pairs (HashMap, TreeMap)\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "import java.util.*;\n\n" +
                                                "public class Collections {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        List<String> list = new ArrayList<>();\n" +
                                                "        list.add(\"Java\");\n" +
                                                "        list.add(\"Python\");\n" +
                                                "        \n" +
                                                "        Set<String> set = new HashSet<>();\n" +
                                                "        set.add(\"Apple\");\n" +
                                                "        set.add(\"Banana\");\n" +
                                                "        \n" +
                                                "        Map<String, Integer> map = new HashMap<>();\n" +
                                                "        map.put(\"Java\", 1);\n" +
                                                "        map.put(\"Python\", 2);\n" +
                                                "        \n" +
                                                "        System.out.println(\"List: \" + list);\n" +
                                                "        System.out.println(\"Set: \" + set);\n" +
                                                "        System.out.println(\"Map: \" + map);\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "List: [Java, Python]\n" +
                                                "Set: [Apple, Banana]\n" +
                                                "Map: {Java=1, Python=2}"));
                topics.add(new LearnTopic("15. ArrayList",
                                "Dynamic arrays, common methods", "Intermediate",
                                "ArrayList is a resizable array implementation of the List interface.\n\n" +
                                                "KEY FEATURES:\n" +
                                                "• Dynamic size (grows automatically)\n" +
                                                "• Allows duplicates\n" +
                                                "• Maintains insertion order\n" +
                                                "• Fast random access\n\n" +
                                                "COMMON METHODS:\n" +
                                                "• add(element): Add element\n" +
                                                "• get(index): Get element at index\n" +
                                                "• remove(index): Remove element\n" +
                                                "• size(): Get size\n" +
                                                "• contains(element): Check if exists\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "import java.util.ArrayList;\n\n" +
                                                "public class ArrayListDemo {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        ArrayList<String> list = new ArrayList<>();\n" +
                                                "        list.add(\"Apple\");\n" +
                                                "        list.add(\"Banana\");\n" +
                                                "        list.add(\"Cherry\");\n" +
                                                "        \n" +
                                                "        System.out.println(\"Size: \" + list.size());\n" +
                                                "        System.out.println(\"First: \" + list.get(0));\n" +
                                                "        System.out.println(\"Contains Apple: \" + list.contains(\"Apple\"));\n"
                                                +
                                                "        \n" +
                                                "        list.remove(1);\n" +
                                                "        System.out.println(\"After removal: \" + list);\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Size: 3\n" +
                                                "First: Apple\n" +
                                                "Contains Apple: true\n" +
                                                "After removal: [Apple, Cherry]"));
                topics.add(new LearnTopic("16. HashMap",
                                "Key-value pairs, hashing", "Intermediate",
                                "HashMap stores key-value pairs and provides fast access using hashing.\n\n" +
                                                "KEY FEATURES:\n" +
                                                "• Stores key-value pairs\n" +
                                                "• No duplicate keys\n" +
                                                "• Fast lookup O(1) average\n" +
                                                "• Not ordered\n\n" +
                                                "COMMON METHODS:\n" +
                                                "• put(key, value): Add/update entry\n" +
                                                "• get(key): Get value by key\n" +
                                                "• containsKey(key): Check if key exists\n" +
                                                "• remove(key): Remove entry\n" +
                                                "• size(): Get number of entries\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "import java.util.HashMap;\n\n" +
                                                "public class HashMapDemo {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        HashMap<String, Integer> map = new HashMap<>();\n" +
                                                "        map.put(\"Apple\", 10);\n" +
                                                "        map.put(\"Banana\", 20);\n" +
                                                "        map.put(\"Cherry\", 30);\n" +
                                                "        \n" +
                                                "        System.out.println(\"Apple count: \" + map.get(\"Apple\"));\n"
                                                +
                                                "        System.out.println(\"Contains Banana: \" + map.containsKey(\"Banana\"));\n"
                                                +
                                                "        System.out.println(\"Size: \" + map.size());\n" +
                                                "        \n" +
                                                "        map.remove(\"Cherry\");\n" +
                                                "        System.out.println(\"After removal: \" + map);\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Apple count: 10\n" +
                                                "Contains Banana: true\n" +
                                                "Size: 3\n" +
                                                "After removal: {Apple=10, Banana=20}"));
                topics.add(new LearnTopic("17. Multithreading",
                                "Thread class, Runnable interface", "Intermediate",
                                "Multithreading allows multiple threads to execute concurrently, improving performance.\n\n"
                                                +
                                                "WAYS TO CREATE THREADS:\n" +
                                                "• Extend Thread class\n" +
                                                "• Implement Runnable interface\n" +
                                                "• Use ExecutorService\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "class MyThread extends Thread {\n" +
                                                "    public void run() {\n" +
                                                "        for (int i = 1; i <= 5; i++) {\n" +
                                                "            System.out.println(\"Thread: \" + i);\n" +
                                                "            try { Thread.sleep(500); } catch (Exception e) {}\n" +
                                                "        }\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "public class Multithreading {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        MyThread t1 = new MyThread();\n" +
                                                "        MyThread t2 = new MyThread();\n" +
                                                "        t1.start();\n" +
                                                "        t2.start();\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT (may vary):\n" +
                                                "Thread: 1\n" +
                                                "Thread: 1\n" +
                                                "Thread: 2\n" +
                                                "Thread: 2\n" +
                                                "..."));
                topics.add(new LearnTopic("18. Lambda Expressions",
                                "Functional programming, arrow syntax", "Advanced",
                                "Lambda expressions provide a concise way to represent anonymous functions.\n\n" +
                                                "SYNTAX:\n" +
                                                "(parameters) -> expression\n" +
                                                "or\n" +
                                                "(parameters) -> { statements }\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "import java.util.Arrays;\n" +
                                                "import java.util.List;\n\n" +
                                                "public class LambdaExpressions {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        List<String> list = Arrays.asList(\"Java\", \"Python\", \"C++\");\n"
                                                +
                                                "        \n" +
                                                "        list.forEach(s -> System.out.println(s));\n" +
                                                "        \n" +
                                                "        list.forEach(System.out::println);\n" +
                                                "        \n" +
                                                "        list.sort((a, b) -> a.compareTo(b));\n" +
                                                "        System.out.println(\"Sorted: \" + list);\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Java\n" +
                                                "Python\n" +
                                                "C++\n" +
                                                "Java\n" +
                                                "Python\n" +
                                                "C++\n" +
                                                "Sorted: [C++, Java, Python]"));
                topics.add(new LearnTopic("19. Streams API",
                                "filter, map, reduce operations", "Advanced",
                                "Streams API provides a functional approach to process collections.\n\n" +
                                                "COMMON OPERATIONS:\n" +
                                                "• filter: Select elements based on condition\n" +
                                                "• map: Transform elements\n" +
                                                "• reduce: Aggregate elements\n" +
                                                "• forEach: Perform action on each element\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "import java.util.Arrays;\n" +
                                                "import java.util.List;\n\n" +
                                                "public class StreamsAPI {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        List<String> list = Arrays.asList(\"Java\", \"JavaScript\", \"Python\", \"C++\");\n"
                                                +
                                                "        \n" +
                                                "        list.stream()\n" +
                                                "            .filter(s -> s.startsWith(\"J\"))\n" +
                                                "            .map(String::toUpperCase)\n" +
                                                "            .forEach(System.out::println);\n" +
                                                "        \n" +
                                                "        int sum = Arrays.asList(1, 2, 3, 4, 5).stream()\n" +
                                                "            .reduce(0, (a, b) -> a + b);\n" +
                                                "        System.out.println(\"Sum: \" + sum);\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "JAVA\n" +
                                                "JAVASCRIPT\n" +
                                                "Sum: 15"));
                topics.add(new LearnTopic("20. Generics",
                                "Type parameters, wildcards", "Advanced",
                                "Generics provide type safety by allowing type parameters in classes and methods.\n\n" +
                                                "BENEFITS:\n" +
                                                "• Type safety at compile time\n" +
                                                "• Eliminates need for casting\n" +
                                                "• Code reusability\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "class Box<T> {\n" +
                                                "    private T item;\n" +
                                                "    \n" +
                                                "    void set(T item) {\n" +
                                                "        this.item = item;\n" +
                                                "    }\n" +
                                                "    \n" +
                                                "    T get() {\n" +
                                                "        return item;\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "public class Generics {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        Box<String> stringBox = new Box<>();\n" +
                                                "        stringBox.set(\"Hello\");\n" +
                                                "        System.out.println(\"String: \" + stringBox.get());\n" +
                                                "        \n" +
                                                "        Box<Integer> intBox = new Box<>();\n" +
                                                "        intBox.set(100);\n" +
                                                "        System.out.println(\"Integer: \" + intBox.get());\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "String: Hello\n" +
                                                "Integer: 100"));
                topics.add(new LearnTopic("21. Design Patterns",
                                "Singleton, Factory, Observer patterns", "Advanced",
                                "Design patterns are reusable solutions to common programming problems.\n\n" +
                                                "SINGLETON PATTERN:\n" +
                                                "Ensures only one instance of a class exists.\n\n" +
                                                "EXAMPLE CODE:\n\n" +
                                                "class Singleton {\n" +
                                                "    private static Singleton instance;\n" +
                                                "    \n" +
                                                "    private Singleton() {}\n" +
                                                "    \n" +
                                                "    public static Singleton getInstance() {\n" +
                                                "        if (instance == null) {\n" +
                                                "            instance = new Singleton();\n" +
                                                "        }\n" +
                                                "        return instance;\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "public class DesignPatterns {\n" +
                                                "    public static void main(String[] args) {\n" +
                                                "        Singleton s1 = Singleton.getInstance();\n" +
                                                "        Singleton s2 = Singleton.getInstance();\n" +
                                                "        System.out.println(\"Same instance: \" + (s1 == s2));\n" +
                                                "    }\n" +
                                                "}\n\n" +
                                                "OUTPUT:\n" +
                                                "Same instance: true"));
                return topics;
        }
        public static class LearnTopic {
                private String title;
                private String description;
                private String level;
                private String content;
                public LearnTopic(String title, String description, String level, String content) {
                        this.title = title;
                        this.description = description;
                        this.level = level;
                        this.content = content;
                }
                public String getTitle() {
                        return title;
                }
                public String getDescription() {
                        return description;
                }
                public String getLevel() {
                        return level;
                }
                public String getContent() {
                        return content;
                }
        }
}