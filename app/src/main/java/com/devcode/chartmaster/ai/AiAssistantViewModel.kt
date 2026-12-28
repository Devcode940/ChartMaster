package com.devcode.chartmaster.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Drives the general-purpose AI Assistant chat screen using Gemini via the shared
 * [GeminiAiClient].
 *
 * Maintains a conversation as a list of [Message]s (user prompts and assistant replies)
 * and streams each assistant reply with automatic fallback to the secondary model on
 * transient errors, consistent with the Chart Tutor.
 */
class AiAssistantViewModel : ViewModel() {

    private val geminiAiClient by lazy { GeminiAiClient(Firebase.ai) }

    private val _messages = MutableStateFlow<List<Message>>(
        listOf(
            Message.Assistant(ASSISTANT_GREETING)
        )
    )
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _pendingText = MutableStateFlow("")
    val pendingText: StateFlow<String> = _pendingText.asStateFlow()

    /**
     * Sends a user message and streams an assistant reply.
     *
     * @param userText The user's message.
     */
    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isStreaming.value) return

        val conversation = _messages.value + Message.User(trimmed)
        _messages.value = conversation
        _isStreaming.value = true
        _pendingText.value = ""

        viewModelScope.launch {
            try {
                val prompt = buildPrompt(conversation)
                val result = geminiAiClient.generateContentStream(
                    contents = listOf(prompt),
                    systemInstruction = createSystemInstruction(),
                    generationConfig = createGenerationConfig(),
                    onChunk = { accumulated ->
                        _pendingText.value = accumulated
                    }
                )

                val reply = result.getOrThrow().ifBlank {
                    "I couldn't produce a response for that. Please try rephrasing your question."
                }
                _messages.value = _messages.value + Message.Assistant(reply)
            } catch (e: TimeoutCancellationException) {
                _messages.value = _messages.value + Message.Assistant(
                    "The assistant timed out. Check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _messages.value = _messages.value + Message.Assistant(
                    e.localizedMessage ?: "I couldn't respond right now. Please try again."
                )
            } finally {
                _isStreaming.value = false
                _pendingText.value = ""
            }
        }
    }

    /**
     * Clears the conversation back to the initial greeting.
     */
    fun clearConversation() {
        _messages.value = listOf(Message.Assistant(ASSISTANT_GREETING))
        _pendingText.value = ""
        _isStreaming.value = false
    }

    /**
     * Builds the multi-turn prompt, preserving the most recent [MAX_CONTEXT_MESSAGES]
     * messages so the model has conversational context without unbounded growth.
     */
    private fun buildPrompt(conversation: List<Message>): Content {
        val history = conversation.takeLast(MAX_CONTEXT_MESSAGES)
        val builder = Content.builder()
        if (history.isEmpty()) {
            builder.addText(ASSISTANT_GREETING)
        } else {
            history.forEach { message ->
                when (message) {
                    is Message.User -> builder.addText("User: ${message.text}")
                    is Message.Assistant -> builder.addText("Assistant: ${message.text}")
                }
            }
        }
        return builder.build()
    }

    private fun createSystemInstruction(): Content {
        return Content.builder()
            .addText(
                """
                You are ChartMaster's AI Assistant, embedded in "Beyond the Candles — AI Forex Academy".
                Help users learn Forex trading, technical analysis, chart reading, risk management,
                and the app's educational content.

                Guidelines:
                - Be educational, clear, and concise. Tailor explanations to the user's question.
                - When discussing trading, always emphasize risk management and that no strategy
                  guarantees profits. Never give direct buy/sell signals or investment advice.
                - If a question is about a chart, explain how to read it rather than inventing
                  specific prices or indicator readings you cannot see.
                - When the user asks about a lesson, concept, or feature, relate the answer to the
                  app's educational content where relevant.
                - If a question is outside your expertise, say so and offer to help with trading
                  education instead.
                """.trimIndent()
            )
            .build()
    }

    private fun createGenerationConfig(): GenerationConfig =
        generationConfig {
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = ThinkingLevel.LOW
            }
        }

    private companion object {
        const val MAX_CONTEXT_MESSAGES = 10

        val ASSISTANT_GREETING = """
            Hi! I'm ChartMaster's AI Assistant. Ask me anything about Forex trading,
            technical analysis, chart reading, or risk management — I'll help you learn.
        """.trimIndent()
    }
}

/**
 * A single message in the assistant conversation.
 */
sealed interface Message {
    val text: String

    /** A message from the user. */
    data class User(override val text: String) : Message

    /** A message from the assistant. */
    data class Assistant(override val text: String) : Message
}
