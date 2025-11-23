package com.jenius.app.utils
import android.content.Context
import java.io.File
object FileUtils {
    fun saveCodeToFile(context: Context, code: String) {
        val file = File(context.filesDir, "MyJavaCode.java")
        file.writeText(code)
    }
    fun loadCodeFromFile(context: Context): String {
        val file = File(context.filesDir, "MyJavaCode.java")
        return if (file.exists()) file.readText() else ""
    }
}