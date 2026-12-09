package com.paannounce.pro.audio

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.paannounce.pro.data.AppLang
import com.paannounce.pro.data.PaSettings
import com.paannounce.pro.data.VoiceGender
import java.util.Locale

/**
 * Wraps Android's TextToSpeech engine. Audio goes out on the normal media stream, so Android
 * routes it to whatever output is active: 3.5 mm jack, USB audio, Bluetooth, PA amplifier input.
 */
class TtsController(context: Context) {

    interface Listener {
        fun onStarted()
        fun onFinished()
        fun onProblem(message: String)
        fun onReady()
    }

    var listener: Listener? = null

    private val main = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingAction: (() -> Unit)? = null
    private var counter = 0

    private data class Pick(val voice: Voice?, val pitchFactor: Float)

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.let { t ->
                    t.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            main.post { listener?.onStarted() }
                        }

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId?.endsWith(LAST_SUFFIX) == true) {
                                main.post { listener?.onFinished() }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            main.post { listener?.onProblem("Speech engine error") }
                        }
                    })
                    ready = true
                    listener?.onReady()
                    pendingAction?.invoke()
                    pendingAction = null
                }
            } else {
                listener?.onProblem("No text-to-speech engine found. Install Google Speech Services.")
            }
        }
    }

    /** Installed voices for the language, Indian variants first, offline voices first. */
    fun voicesFor(lang: AppLang): List<Voice> {
        val t = tts
        if (t == null || !ready) return emptyList()
        val code = Locale.forLanguageTag(lang.tag).language
        val all: List<Voice> = try {
            t.voices?.toList() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        val byLang = all.filter {
            it.locale.language == code && !(it.features?.contains("notInstalled") ?: false)
        }
        val india = byLang.filter { it.locale.country == "IN" }
        return (if (india.isNotEmpty()) india else byLang)
            .sortedWith(compareBy({ it.isNetworkConnectionRequired }, { it.name }))
    }

    fun speak(text: String, s: PaSettings) {
        val job = { doSpeak(text, s) }
        if (ready) job() else pendingAction = job
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun isBad(result: Int) =
        result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED

    private fun doSpeak(text: String, s: PaSettings) {
        val t = tts ?: return
        t.stop()

        var r = t.setLanguage(Locale.forLanguageTag(s.lang.tag))
        if (isBad(r) && s.lang == AppLang.ENGLISH) r = t.setLanguage(Locale.US)
        if (isBad(r)) {
            listener?.onProblem(
                "${s.lang.label} voice is not installed. Open Settings > Text-to-speech to install it."
            )
            return
        }

        val pick = choose(s)
        pick.voice?.let { t.voice = it }      // must come after setLanguage()
        t.setSpeechRate(s.speed.coerceIn(0.3f, 2.0f))
        t.setPitch((s.pitch * pick.pitchFactor).coerceIn(0.3f, 2.0f))

        val limit = (TextToSpeech.getMaxSpeechInputLength() - 100).coerceAtLeast(500)
        val chunks = chunk(text, limit)
        val base = ++counter
        chunks.forEachIndexed { i, part ->
            val id = if (i == chunks.lastIndex) "pa_${base}_$i$LAST_SUFFIX" else "pa_${base}_$i"
            t.speak(part, TextToSpeech.QUEUE_ADD, null, id)
        }
    }

    private fun guessGender(v: Voice): VoiceGender? {
        val n = v.name.lowercase(Locale.ROOT)
        return when {
            "female" in n -> VoiceGender.FEMALE
            "male" in n -> VoiceGender.MALE
            else -> null
        }
    }

    private fun choose(s: PaSettings): Pick {
        val list = voicesFor(s.lang)
        if (list.isEmpty()) return Pick(null, if (s.gender == VoiceGender.MALE) 0.8f else 1f)

        s.voiceName?.let { n ->
            list.firstOrNull { it.name == n }?.let { return Pick(it, 1f) }
        }
        list.firstOrNull { guessGender(it) == s.gender }?.let { return Pick(it, 1f) }

        // Voice names carry no gender hint: pick first/last voice and shift pitch for Male
        // so the two options still sound different. User can pick an exact voice in Settings.
        val v = if (s.gender == VoiceGender.FEMALE) list.first() else list.last()
        return Pick(v, if (s.gender == VoiceGender.MALE) 0.8f else 1f)
    }

    private fun chunk(text: String, max: Int): List<String> {
        val sentences = text.trim().split(Regex("(?<=[.!?।;\\n])\\s*")).filter { it.isNotBlank() }
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        for (sentence in sentences) {
            var piece = sentence
            while (piece.length > max) {
                if (sb.isNotEmpty()) {
                    out += sb.toString()
                    sb.clear()
                }
                out += piece.substring(0, max)
                piece = piece.substring(max)
            }
            if (sb.isNotEmpty() && sb.length + piece.length + 1 > max) {
                out += sb.toString()
                sb.clear()
            }
            if (sb.isNotEmpty()) sb.append(' ')
            sb.append(piece)
        }
        if (sb.isNotEmpty()) out += sb.toString()
        return out.ifEmpty { listOf(text) }
    }

    private companion object {
        const val LAST_SUFFIX = "_last"
    }
}
