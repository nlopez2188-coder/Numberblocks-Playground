package com.example.tts

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID

class NumberblocksTtsManager(
    context: Context,
    private val onSpeakStateChanged: (blockId: Int, isSpeaking: Boolean) -> Unit
) : TextToSpeech.OnInitListener {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false
    private val utteranceToBlockId = mutableMapOf<String, Int>()

    var isMuted: Boolean = false
        set(value) {
            field = value
            if (value) {
                stop()
            }
        }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            val result = engine.setLanguage(Locale.US)
            isReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            engine.setSpeechRate(1.02f)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    val id = utteranceId?.let { utteranceToBlockId[it] } ?: return
                    if (id > 0) {
                        mainHandler.post { onSpeakStateChanged(id, true) }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    val id = utteranceId?.let { utteranceToBlockId.remove(it) } ?: return
                    if (id > 0) {
                        mainHandler.post { onSpeakStateChanged(id, false) }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    val id = utteranceId?.let { utteranceToBlockId.remove(it) } ?: return
                    if (id > 0) {
                        mainHandler.post { onSpeakStateChanged(id, false) }
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    val id = utteranceId?.let { utteranceToBlockId.remove(it) } ?: return
                    if (id > 0) {
                        mainHandler.post { onSpeakStateChanged(id, false) }
                    }
                }
            })
        }
    }

    fun speak(text: String, pitch: Float = 1.0f, blockId: Int = -1) {
        if (isMuted || !isReady) return
        val engine = tts ?: return
        val utteranceId = UUID.randomUUID().toString()
        if (blockId > 0) {
            utteranceToBlockId[utteranceId] = blockId
        }
        engine.setPitch(pitch.coerceIn(0.6f, 1.6f))
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        utteranceToBlockId.clear()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
        utteranceToBlockId.clear()
    }
}
