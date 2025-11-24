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
//If your app has a code editor, the user may:
//
//write some Java code
//
//close the app
//
//open app again
//
//you want to restore the last written code
//
//This utility makes that possible.