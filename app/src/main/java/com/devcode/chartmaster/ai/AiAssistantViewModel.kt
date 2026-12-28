package com.devcode.chartmaster.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.role
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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
     * A transient, user-friendly error message shown as a dismissible banner. Errors are
     * never appended to [messages] so raw exception text cannot leak into future prompts.
     */
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** The in-flight generation job, if any; cancelled when the conversation is cleared. */
    private var activeGenerationJob: Job? = null

    /**
     * Sends a user message and streams an assistant reply.
     *
     * @param userText The user's message.
     */
    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isStreaming.value) return

        _error.value = null
        val conversation = _messages.value + Message.User(trimmed)
        _messages.value = conversation
        _isStreaming.value = true
        _pendingText.value = ""

        activeGenerationJob = viewModelScope.launch {
            try {
                val prompt = buildPrompt(conversation)
                val result = geminiAiClient.generateContentStream(
                    contents = prompt,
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
                // Surface failures as transient UI state only — never as assistant messages,
                // so raw error text cannot leak into future prompts.
                _error.value = friendlyAiError(e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = friendlyAiError(e)
            } finally {
                _isStreaming.value = false
                _pendingText.value = ""
                activeGenerationJob = null
            }
        }
    }

    /**
     * Clears the conversation back to the initial greeting. Any in-flight generation is
     * cancelled first so a stale response can never append itself to the cleared chat.
     */
    fun clearConversation() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        _messages.value = listOf(Message.Assistant(ASSISTANT_GREETING))
        _pendingText.value = ""
        _isStreaming.value = false
        _error.value = null
    }

    /**
     * Builds the multi-turn prompt as proper role-based turns (user/model alternation)
     * rather than string-prefixed text flattened into a single turn. Only real user and
     * assistant messages are included; the greeting is implicit in the system instruction.
     */
    internal fun buildPrompt(conversation: List<Message>): List<Content> {
        return conversation
            .takeLast(MAX_CONTEXT_MESSAGES)
            .filterNot { it is Message.Assistant && it.text == ASSISTANT_GREETING }
            .map { message ->
                content {
                    role = if (message is Message.User) "user" else "model"
                    addText(message.text)
                }
            }
    }

    /** Dismisses the currently displayed [error] banner. */
    fun dismissError() {
        _error.value = null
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
