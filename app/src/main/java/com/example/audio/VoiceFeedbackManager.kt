package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.domain.MathCurriculum
import java.util.Locale

class VoiceFeedbackManager(context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady: Boolean = false
    @Volatile
    private var soundEnabled: Boolean = true

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts
                    engine?.language = Locale.US
                    engine?.setPitch(1.12f)
                    engine?.setSpeechRate(0.92f)
                    isReady = true
                }
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            runCatching { tts?.stop() }
        }
    }

    fun speak(text: String) {
        if (!soundEnabled || !isReady || text.isBlank()) return
        runCatching {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "math_star_${System.currentTimeMillis()}")
        }
    }

    fun speakCorrect(): String {
        val phrase = MathCurriculum.correctFeedbackPhrases.random()
        speak(phrase)
        return phrase
    }

    fun speakIncorrect(): String {
        val phrase = MathCurriculum.incorrectFeedbackPhrases.random()
        speak(phrase)
        return phrase
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isReady = false
    }
}
