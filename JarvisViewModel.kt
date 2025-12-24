package com.example.jarvis.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jarvis.data.ChatMessage
import com.example.jarvis.repository.JarvisRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class JarvisViewModel : ViewModel() {
    
    private val repository = JarvisRepository()
    
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()
    
    init {
        // Приветственное сообщение
        addMessage("Привет, Евсей! Я Jarvis, ваш персональный ассистент. Чем могу помочь?", false)
    }
    
    fun sendMessage(text: String) {
        // Добавляем сообщение пользователя
        addMessage(text, true)
        
        viewModelScope.launch {
            _isLoading.value = true
            
            try {
                // Отправляем запрос к AI
                val response = repository.processRequest(text)
                addMessage(response, false)
                
                // Автоматически выполняем команды
                executeCommandIfNeeded(response)
                
            } catch (e: Exception) {
                addMessage("Извините, произошла ошибка: ${e.message}", false)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun addMessage(text: String, isUser: Boolean) {
        val timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val newMessage = ChatMessage(
            text = text,
            isUser = isUser,
            timestamp = timestamp
        )
        
        _messages.value = _messages.value + newMessage
    }
    
    private fun executeCommandIfNeeded(response: String) {
        viewModelScope.launch {
            repository.executeCommand(response)
        }
    }
}
