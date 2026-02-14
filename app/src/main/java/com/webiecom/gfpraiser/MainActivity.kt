package com.webiecom.gfpraiser

import android.graphics.Typeface
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.security.KeyStore
import kotlin.random.Random


class MainActivity : AppCompatActivity() {

    // OkHttpClient instance
    private val client = OkHttpClient()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val textView: TextView = findViewById(R.id.textView)
        textView.setTypeface(null, Typeface.BOLD)

        val languages = arrayOf("German", "English", "Traditional Chinese (without pinyin")
        val randomIndexLang = Random.nextInt(0, languages.size)
        val language = languages[randomIndexLang]

        val adjectives = arrayOf("creative", "dirty", "smart", "short", "mechanical", "romantic", "humorous", "cheesy", "normal", "ridiculous", "cheerful", "poetic", "wild", "peaceful", "gentle", "kind", "ambiguous")
        val randomIndexAdj = Random.nextInt(0, adjectives.size)
        val adjective = adjectives[randomIndexAdj]

        val inclusions = arrayOf("Taiwan", "Flamingo", "Pig", "Camping Van", "Sunshine", "Quietstreet", "Duolingo", "Formosa", "Tainan", "Hiking", "Hönggerberg", "Nature", "Bubble Tea", "Sonnenschwein", "Sunshine")
        val randomIndexIncl = Random.nextInt(0, inclusions.size)
        val inclusion = inclusions[randomIndexIncl]

        val jsonBody = """
            {
              "contents": [
                {
                  "parts": [
                    {
                      "text": "Praise my girlfriend in $language! One version! Only use this language! Be $adjective and include $inclusion!"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val requestBody = jsonBody.toRequestBody("application/json".toMediaType())

        // Make the API request asynchronously using Coroutine
        CoroutineScope(Dispatchers.IO).launch {
            val response = makeApiRequest(requestBody)

            withContext(Dispatchers.Main) {
                // Handle the response (e.g., display the answer in the UI)
                if (response != null && response.isSuccessful) {
                    val answer =
                        response.body?.string() // Assuming the answer is in the response body

                    try {
                        val jsonResponse = JSONObject(answer)
                        val candidates = jsonResponse.getJSONArray("candidates")

                        // Get the first candidate (if exists)
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.getJSONObject("content")
                        val parts = content.getJSONArray("parts")

                        // Get the first part (if exists)
                        val firstPart = parts.getJSONObject(0)
                        val aiExplanation = firstPart.getString("text")
                        println("Here: " + aiExplanation)

                        // Display the explanation in the TextView
                        textView.text = aiExplanation
                    } catch (e: Exception) {
                        textView.text = "Some error, still I praise you!"
                        e.printStackTrace()
                    }
                } else if (response?.code == 429) {
                    textView.text =
                        "Sorry, but AI already praised you enough for now! You are still great!"
                } else if (response?.code == null){
                    textView.text = "You are possibly offline. Connect to the internet. You are also amazing offline, but try it again online!"
                } else
                {
                    print("RESPONSE")
                    print(response.body)
                    textView.text = "Error: ${response.code}"
                }
            }
        }
    }

    // Function to make the POST API request using OkHttp
    private fun makeApiRequest(requestBody: RequestBody): Response? {
        // Prepare the request
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent")
            .post(requestBody)
            .addHeader("Content-Type", "application/json")
            .addHeader("x-goog-api-key", "AIzaSyDWLQ4TF20yqR8XjIyWoFTgtcHmGi5DUm8")
            .build()

        // Execute the request
        return try {
            client.newCall(request).execute()
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
}