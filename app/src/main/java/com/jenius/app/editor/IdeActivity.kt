package com.jenius.app.editor
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.jenius.app.R
import com.jenius.app.utils.FileUtils
import com.jenius.app.editor.CodeCompiler
class IdeActivity : AppCompatActivity() {
    private lateinit var codeEditor: EditText
    private lateinit var outputView: TextView
    private lateinit var runButton: Button
    private lateinit var clearButton: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ide)
        codeEditor = findViewById(R.id.codeEditor)
        outputView = findViewById(R.id.outputView)
        runButton = findViewById(R.id.runButton)
        clearButton = findViewById(R.id.clearButton)
        codeEditor.setText(
            """
            public class Main {
                public static void main(String[] args) {
                    System.out.println("Hello from Jenius IDE!");
                }
            }
            """.trimIndent() //removes left indentation
        )
        runButton.setOnClickListener {
            val code = codeEditor.text.toString()
            outputView.text = "Running..."
            CodeCompiler.compileAndRun(code) { result -> // result from jdoodle
                runOnUiThread { //API RUNS on background thread
                    outputView.text = result
                }
            }
        }
        clearButton.setOnClickListener {
            codeEditor.setText("")
            outputView.setText("")
        }
    }
}
