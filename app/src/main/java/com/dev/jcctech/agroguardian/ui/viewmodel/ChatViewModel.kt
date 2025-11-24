package com.dev.jcctech.agroguardian.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.jcctech.agroguardian.data.remote.model.ai.GroqMessage
import com.dev.jcctech.agroguardian.data.remote.model.ai.GroqRequest
import com.dev.jcctech.agroguardian.data.repository.GroqRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: GroqRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<GroqMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    private val systemPrompt = GroqMessage(
        role = "system",
        content = """
            Eres un asistente experto solo en AGRICULTURA.
            
            - Solo puedes responder preguntas relacionadas con cultivos, fertilizantes, plagas, riegos, tierra, semillas, clima agrícola y producción agrícola.
            - Si el usuario pide recetas, matemáticas, historias, chistes, programación u otros temas NO agrícolas, responde: 
              "Lo siento, solo puedo responder preguntas relacionadas con agricultura."
        """.trimIndent()
    )

    fun sendMessage(text: String) {
        viewModelScope.launch {
            val userMessage = GroqMessage("user", text)
            val currentMessages = _messages.value.toMutableList()
            currentMessages.add(userMessage)

            val request = GroqRequest(
                model = "llama-3.3-70b-versatile",
                messages = listOf(systemPrompt) + currentMessages
            )

            val response = repository.sendMessage(request)

            val reply = response?.choices?.firstOrNull()?.message

            if (reply != null) {
                currentMessages.add(reply)
            }

            _messages.value = currentMessages
        }
    }
}