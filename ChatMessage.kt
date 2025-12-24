package com.example.jarvis.data

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: String
)
