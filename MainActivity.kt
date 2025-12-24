package com.example.jarvis

// В начале файла добавьте:
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicNone
import androidx.compose.material.icons.filled.Send
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.jarvis.ui.theme.JarvisAITheme
import com.example.jarvis.viewmodel.JarvisViewModel
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    
    private val viewModel = JarvisViewModel()
    private val speechRecognizerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            results?.get(0)?.let { recognizedText ->
                viewModel.sendMessage(recognizedText)
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        requestPermissions()
        
        setContent {
            JarvisAITheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChatScreen(viewModel)
                }
            }
        }
    }
    
    private fun requestPermissions() {
        val permissions = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.INTERNET
        )
        
        if (permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }) {
            requestPermissions(permissions, 1)
        }
    }
    
    private fun startVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Скажите команду...")
        }
        
        if (intent.resolveActivity(packageManager) != null) {
            speechRecognizerLauncher.launch(intent)
        } else {
            Toast.makeText(this, "Голосовой ввод не поддерживается", Toast.LENGTH_SHORT).show()
        }
    }
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun ChatScreen(viewModel: JarvisViewModel) {
        val messages by viewModel.messages.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()
        val isListening by viewModel.isListening.collectAsState()
        val scrollState = rememberScrollState()
        var userInput by remember { mutableStateOf("") }
        val scope = rememberCoroutineScope()
        
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Заголовок
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E88E5))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🤖 Jarvis AI Assistant",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Ваш персональный ассистент",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
            
            // История сообщений
            LazyColumn(
                modifier = Modifier.weight(1f).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    MessageBubble(message)
                }
                
                if (isLoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(40.dp))
                        }
                    }
                }
            }
            
            // Панель ввода
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Поле ввода текста
                        OutlinedTextField(
                            value = userInput,
                            onValueChange = { userInput = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("Введите сообщение...") },
                            singleLine = true
                        )
                        
                        // Кнопка отправки
                        IconButton(
                            onClick = {
                                if (userInput.isNotBlank()) {
                                    viewModel.sendMessage(userInput)
                                    userInput = ""
                                }
                            },
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Send,
                                contentDescription = "Отправить",
                                tint = if (isLoading) Color.Gray else MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        // Кнопка голосового ввода
                        IconButton(
                            onClick = {
                                if (!isListening) {
                                    startVoiceRecognition()
                                }
                            },
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = if (isListening) 
                                    androidx.compose.material.icons.Icons.Default.Mic 
                                else 
                                    androidx.compose.material.icons.Icons.Default.MicNone,
                                contentDescription = "Голосовой ввод",
                                tint = if (isListening) Color.Red else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    
                    // Быстрые команды
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Время", "Дата", "Шутка", "Погода").forEach { cmd ->
                            TextButton(
                                onClick = { viewModel.sendMessage(cmd) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(cmd, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        
        LaunchedEffect(messages.size) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }
    
    @Composable
    fun MessageBubble(message: ChatMessage) {
        val isUser = message.isUser
        val alignment = if (isUser) Alignment.End else Alignment.Start
        val bubbleColor = if (isUser) 
            MaterialTheme.colorScheme.primary 
        else 
            MaterialTheme.colorScheme.surfaceVariant
        
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = alignment
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = bubbleColor),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .padding(horizontal = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = if (isUser) "👤 Вы" else "🤖 Jarvis",
                        fontSize = 12.sp,
                        color = if (isUser) Color.White else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = message.text,
                        fontSize = 16.sp,
                        color = if (isUser) Color.White else Color.Black
                    )
                    Text(
                        text = message.timestamp,
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
