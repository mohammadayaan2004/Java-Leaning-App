package com.jenius.app.editor
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
object CodeCompiler {
    private val client = OkHttpClient()
    fun compileAndRun(code: String, callback: (String) -> Unit) {
        val payload = JSONObject().apply { //Creates JSON body for API.
            put("script", code)
            put("language", "java")
            put("versionIndex", "4")
            put("clientId", "e0f22e214c503cd7e3fb10f14f6be310")
            put("clientSecret", "5813594ef4620f151a25101f83944b10ddebef6c4adff53abbd9eb06afb16bff")
        }
        val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
        val body = payload.toString().toRequestBody(mediaType)
        val request = Request.Builder()
            .url("https://api.jdoodle.com/v1/execute")
            .post(body)
            .build()
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback("Network error: ${e.message ?: "unknown"}")
            }
            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    val respBodyString = resp.body?.string()
                    if (!resp.isSuccessful) {
                        callback("HTTP ${resp.code}: ${respBodyString ?: "empty response"}")
                        return
                    }
                    if (respBodyString == null) {
                        callback("Empty response body")
                        return
                    }
                    try {
                        val json = JSONObject(respBodyString)
                        val output = json.optString("output", json.optString("error", "No output"))
                        callback(output)
                    } catch (e: Exception) {
                        callback("Response parsing error: ${e.message ?: "unknown"}\nRaw: $respBodyString")
                    }
                }
            }
        })
    }
}
//Takes Java code typed by the user.
//Packs that Java code into a JSON body.
//Sends it to JDoodle API using OkHttp.
//JDoodle compiles + runs the code.
//JDoodle sends output/error.
//Your app reads JSON output.
//Shows result on your app screen using callback.


//Library	                 Why imported	                   Functions/Keywords used
//okhttp3.Call	         Represents the network call	     Used in onFailure, onResponse
//okhttp3.Callback  	 Needed for async response	         Used when overriding onFailure, onResponse
//okhttp3.OkHttpClient	 To make HTTP calls	                 OkHttpClient()
//okhttp3.Request	     Build HTTP request	                 .url(), .post(), .build()
//okhttp3.Response	     API response handler	              resp.body?.string()
//toMediaTypeOrNull	     Convert string → MediaType	         Used to create JSON request type
//toRequestBody	         Convert String → RequestBody	        Used for POST API body
//JSONObject	         JSON body creation	                       put(), optString()
//IOException	         Handle network errors	                  Used in onFailure