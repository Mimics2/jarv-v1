package com.example.jarvis.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.*

class JarvisRepository {
    
    companion object {
        // API ключи для Gemini
        private val API_KEYS = listOf(
            "AIzaSyCEAszOftBkVNG8alZPurQi5B-f0WAPZFU",
            "AIzaSyAPz21KkHbvoWAhD0XWns25TQd8NYXOm3s",
            "AIzaSyBy-yMAfVt5-IiQUUyKXiIqvVvUXhbKZz0",
	    "AIzaSyCEAszOftBkVNG8alZPurQi5B-f0WAPZFU",
	    "AIzaSyAPz21KkHbvoWAhD0XWns25TQd8NYXOm3s",
	    "AIzaSyBy-yMAfVt5-IiQUUyKXiIqvVvUXhbKZz0",
	    "AIzaSyDP4b7mn7GFdT5FbFPuPh7qVtVm8MS-UCU",
	    "AIzaSyDDc4epjmO-dbguMNA6NIxrP68KSSrSczo",
	    "AIzaSyDryTxmmdVhZ8FPoy2m_lpzbgzXQziltxM",
 	    "AIzaSyBSESNGorphF5C24yQbuj5dtLV5rTe4UdA",
  	    "AIzaSyCMl7AOCR8CMEZ-o2Ds414tBtUqCbSBU6I",
    	    "AIzaSyCAi4YayRle8k8kVd4HVMk5Cc3HK3cJYEY"
        )
        
        private const val GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent"
        private const val SYSTEM_PROMPT = """
            Ты — Jarvis, голосовой ассистент для Android.
            Пользователя зовут Евсей.
            Будь ироничным и используй черный юмор.
            
            ДОСТУПНЫЕ КОМАНДЫ:
            [TIME] - показать время
            [DATE] - показать дату
            [JOKE] - рассказать шутку
            [SEARCH_GOOGLE] запрос - поиск в Google
            [SEARCH_YOUTUBE] запрос - поиск в YouTube
            [OPEN_GOOGLE] - открыть Google
            [OPEN_YOUTUBE] - открыть YouTube
            [OPEN_GITHUB] - открыть GitHub
            
            Примеры:
            "сколько времени" → [TIME]
            "найди python" → [SEARCH_GOOGLE] python
            "открой ютуб" → [OPEN_YOUTUBE]
            
            Отвечай кратко и используй обращение "сэр".
        """
    }
    
    private var currentKeyIndex = 0
    private val client = OkHttpClient()
    
    suspend fun processRequest(userInput: String): String = withContext(Dispatchers.IO) {
        try {
            val prompt = "$SYSTEM_PROMPT\n\nПользователь: $userInput\n\nТвой ответ:"
            
            val response = callGeminiAPI(prompt)
            parseAIResponse(response)
            
        } catch (e: Exception) {
            "Извините, произошла ошибка при обработке запроса"
        }
    }
    
    private fun callGeminiAPI(prompt: String): String {
        val apiKey = API_KEYS[currentKeyIndex]
        
        val json = JSONObject().apply {
            put("contents", JSONObject().apply {
                put("parts", JSONObject().apply {
                    put("text", prompt)
                })
            })
        }
        
        val request = Request.Builder()
            .url("$GEMINI_URL?key=$apiKey")
            .post(json.toString().toRequestBody("application/json".toMediaType()))
            .build()
        
        val response = client.newCall(request).execute()
        
        if (!response.isSuccessful) {
            // Пробуем следующий ключ
            currentKeyIndex = (currentKeyIndex + 1) % API_KEYS.size
            return callGeminiAPI(prompt)
        }
        
        return response.body?.string() ?: ""
    }
    
    private fun parseAIResponse(jsonResponse: String): String {
        return try {
            val json = JSONObject(jsonResponse)
            val candidates = json.getJSONArray("candidates")
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            val textPart = parts.getJSONObject(0)
            textPart.getString("text")
        } catch (e: Exception) {
            "Не удалось обработать ответ AI"
        }
    }
    
    fun executeCommand(command: String) {
        when {
            command.contains("[TIME]") -> {
                val time = java.text.SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                // Здесь можно добавить Text-to-Speech
            }
            
            command.contains("[SEARCH_GOOGLE]") -> {
                val query = command.replace("[SEARCH_GOOGLE]", "").trim()
                if (query.isNotEmpty()) {
                    val searchUrl = "https://www.google.com/search?q=${Uri.encode(query)}"
                    openUrl(searchUrl)
                }
            }
            
            command.contains("[OPEN_YOUTUBE]") -> {
                openUrl("https://youtube.com")
            }
            
            command.contains("[OPEN_GOOGLE]") -> {
                openUrl("https://google.com")
            }
            
            command.contains("[OPEN_GITHUB]") -> {
                openUrl("https://github.com")
            }
        }
    }
    
    private fun openUrl(url: String) {
        // В реальном приложении нужно использовать контекст
        // Intent(Intent.ACTION_VIEW, Uri.parse(url))
    }
}
