package com.example.tts

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class TtsUiState(
    val isReady: Boolean = false,
    val isInitializing: Boolean = true,
    val isUnavailable: Boolean = false,
    val activeUtteranceId: String? = null,
    val resolvedEngine: String = "",
    val resolvedLanguage: String = ""
)

class EnglishTtsController(private val context: Context) {

    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var onUnavailable: (() -> Unit)? = null

    init {
        initEngine()
    }

    private fun initEngine() {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                val engine = tts
                if (status != TextToSpeech.SUCCESS || engine == null) {
                    _state.update {
                        it.copy(isReady = false, isInitializing = false, isUnavailable = true)
                    }
                    return@TextToSpeech
                }
                val langResult = engine.setLanguage(Locale.US)
                val fallbackResult = if (
                    langResult == TextToSpeech.LANG_MISSING_DATA ||
                    langResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    engine.setLanguage(Locale.ENGLISH)
                } else {
                    langResult
                }
                val ok = fallbackResult != TextToSpeech.LANG_MISSING_DATA &&
                    fallbackResult != TextToSpeech.LANG_NOT_SUPPORTED
                attachUtteranceListener(engine)
                _state.update {
                    it.copy(
                        isReady = ok,
                        isInitializing = false,
                        isUnavailable = !ok,
                        resolvedEngine = engine.defaultEngine.orEmpty(),
                        resolvedLanguage = engine.language?.displayName.orEmpty()
                    )
                }
            }
        }.onFailure {
            _state.update {
                it.copy(isReady = false, isInitializing = false, isUnavailable = true)
            }
        }
    }

    private fun attachUtteranceListener(engine: TextToSpeech) {
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.update { it.copy(activeUtteranceId = utteranceId) }
            }

            override fun onDone(utteranceId: String?) {
                _state.update {
                    if (it.activeUtteranceId == utteranceId) it.copy(activeUtteranceId = null) else it
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.update {
                    if (it.activeUtteranceId == utteranceId) it.copy(activeUtteranceId = null) else it
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _state.update {
                    if (it.activeUtteranceId == utteranceId) it.copy(activeUtteranceId = null) else it
                }
            }
        })
    }

    fun setOnUnavailableListener(listener: (() -> Unit)?) {
        onUnavailable = listener
    }

    fun speak(text: String, slow: Boolean = false, utteranceId: String = "utt"): Boolean {
        val current = _state.value
        if (current.activeUtteranceId == utteranceId) {
            stop()
            return true
        }
        val engine = tts
        if (engine == null || !current.isReady) {
            onUnavailable?.invoke()
            return false
        }
        engine.setSpeechRate(if (slow) 0.7f else 1.0f)
        val res = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        return if (res == TextToSpeech.SUCCESS) {
            _state.update { it.copy(activeUtteranceId = utteranceId) }
            true
        } else {
            onUnavailable?.invoke()
            false
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
        _state.update { it.copy(activeUtteranceId = null) }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    companion object {
        fun openTtsSettings(context: Context) {
            val intent = Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }
}
