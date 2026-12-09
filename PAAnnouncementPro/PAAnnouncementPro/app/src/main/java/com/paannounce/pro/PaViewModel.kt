package com.paannounce.pro

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.paannounce.pro.audio.FilePlayer
import com.paannounce.pro.audio.SpeechInput
import com.paannounce.pro.audio.TtsController
import com.paannounce.pro.audio.VoiceRecorder
import com.paannounce.pro.data.Announcement
import com.paannounce.pro.data.AnnouncementRepository
import com.paannounce.pro.data.AppLang
import com.paannounce.pro.data.AudioState
import com.paannounce.pro.data.BuiltInAnnouncements
import com.paannounce.pro.data.PaSettings
import com.paannounce.pro.data.SettingsStore
import com.paannounce.pro.data.VoiceGender
import com.paannounce.pro.data.VoiceOption
import com.paannounce.pro.importer.TextImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt

class PaViewModel(app: Application) : AndroidViewModel(app) {

    private val ctx: Context = app.applicationContext
    private val repo = AnnouncementRepository(ctx)
    private val store = SettingsStore(ctx)
    private val audioManager = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val main = Handler(Looper.getMainLooper())

    private val tts = TtsController(ctx)
    private val filePlayer = FilePlayer(ctx)
    private val speechInput = SpeechInput(ctx)
    private val recorder = VoiceRecorder(ctx)

    // ---- UI state -------------------------------------------------------------------------
    var text by mutableStateOf("")
    var state by mutableStateOf(AudioState.IDLE)
    var message by mutableStateOf("Ready")
    var settings by mutableStateOf(store.load())
    var volume by mutableStateOf(readVolume())
    var repeat by mutableStateOf(false)
    var custom by mutableStateOf(repo.loadCustom())
    var favorites by mutableStateOf(repo.favorites())
    var recordings by mutableStateOf(recorder.list())
    var importedName by mutableStateOf("")
    var importedText by mutableStateOf("")
    var voices by mutableStateOf<List<VoiceOption>>(emptyList())

    val allAnnouncements: List<Announcement>
        get() = repo.builtIn() + custom

    // ---- internals ------------------------------------------------------------------------
    private sealed interface Last {
        data class Speech(val text: String) : Last
        data class Audio(val uri: Uri) : Last
    }

    private var last: Last? = null
    private var token = 0

    init {
        tts.listener = object : TtsController.Listener {
            override fun onStarted() {
                if (state == AudioState.SPEAKING) this@PaViewModel.message = "Speaking..."
            }

            override fun onFinished() {
                if (state != AudioState.SPEAKING) return
                val l = last
                if (repeat && l is Last.Speech) {
                    val t = token
                    main.postDelayed({
                        if (token == t && state == AudioState.SPEAKING) {
                            if (repeat) {
                                tts.speak(l.text, settings)
                            } else {
                                state = AudioState.IDLE
                                this@PaViewModel.message = "Finished"
                            }
                        }
                    }, REPEAT_GAP_MS)
                } else {
                    state = AudioState.IDLE
                    this@PaViewModel.message = "Finished"
                }
            }

            override fun onProblem(message: String) {
                state = AudioState.IDLE
                this@PaViewModel.message = message
            }

            override fun onReady() {
                refreshVoices()
            }
        }
        filePlayer.onFinished = {
            if (state == AudioState.PLAYING) {
                state = AudioState.IDLE
                message = "Finished"
            }
        }
    }

    // ---- speaking & playback --------------------------------------------------------------
    fun speak(content: String) {
        val t = content.trim()
        if (t.isEmpty()) {
            message = "Type or choose an announcement first"
            return
        }
        haltOutput()
        last = Last.Speech(t)
        state = AudioState.SPEAKING
        message = "Preparing voice..."
        tts.speak(t, settings)
    }

    fun playAnnouncement(a: Announcement) {
        text = a.text
        speak(a.text)
    }

    fun emergency() {
        BuiltInAnnouncements.all
            .firstOrNull { it.id == BuiltInAnnouncements.EVACUATION_ID }
            ?.let { playAnnouncement(it) }
    }

    fun playAudio(uri: Uri, label: String = "audio file") {
        haltOutput()
        last = Last.Audio(uri)
        state = AudioState.PLAYING
        message = "Playing $label"
        filePlayer.play(uri, repeat) { err ->
            state = AudioState.IDLE
            message = err
        }
    }

    fun playRecording(file: File) = playAudio(Uri.fromFile(file), file.name)

    fun toggleRepeat() {
        repeat = !repeat
        filePlayer.setLooping(repeat)
        message = if (repeat) "Repeat ON" else "Repeat OFF"
    }

    fun stopAll() {
        val wasRecording = state == AudioState.RECORDING
        haltOutput()
        if (wasRecording) {
            stopRecording()
        } else {
            state = AudioState.IDLE
            message = "Stopped"
        }
    }

    /** Stops anything that is currently making or capturing sound (except the recorder). */
    private fun haltOutput() {
        token++
        speechInput.cancel()
        tts.stop()
        filePlayer.stop()
    }

    fun testVoice() {
        speak(
            when (settings.lang) {
                AppLang.ENGLISH -> "This is a test of the public address system."
                AppLang.TAMIL -> "இது பொது அறிவிப்பு அமைப்பின் சோதனை."
                AppLang.HINDI -> "यह सार्वजनिक घोषणा प्रणाली का परीक्षण है।"
            }
        )
    }

    // ---- speech to text -------------------------------------------------------------------
    fun startListening() {
        haltOutput()
        if (!speechInput.isAvailable()) {
            state = AudioState.IDLE
            message = "Speech recognition is not available on this device"
            return
        }
        state = AudioState.LISTENING
        message = "Listening... speak now"
        speechInput.start(
            languageTag = settings.lang.tag,
            onPartial = { text = it },
            onFinal = { heard ->
                if (state == AudioState.LISTENING) {
                    state = AudioState.IDLE
                    if (heard.isBlank()) {
                        message = "Nothing heard"
                    } else {
                        text = heard
                        speak(heard)      // convert straight to audio and play
                    }
                }
            },
            onFail = { err ->
                if (state == AudioState.LISTENING) {
                    state = AudioState.IDLE
                    message = err
                }
            }
        )
    }

    fun finishListening() {
        speechInput.finish()
    }

    // ---- volume ---------------------------------------------------------------------------
    private fun maxVolume() = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)

    private fun readVolume(): Float =
        audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume()

    fun refreshVolume() {
        volume = readVolume()
    }

    fun changeVolume(v: Float) {
        volume = v
        try {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (v * maxVolume()).roundToInt(), 0)
        } catch (e: SecurityException) {
            message = "Volume is locked by device policy"
        }
    }

    // ---- announcements --------------------------------------------------------------------
    fun saveAnnouncement(id: String?, title: String, body: String) {
        custom = if (id == null) {
            custom + Announcement(UUID.randomUUID().toString(), title.trim(), body.trim())
        } else {
            custom.map { if (it.id == id) it.copy(title = title.trim(), text = body.trim()) else it }
        }
        repo.saveCustom(custom)
    }

    fun deleteAnnouncement(id: String) {
        custom = custom.filterNot { it.id == id }
        favorites = favorites - id
        repo.saveCustom(custom)
        repo.setFavorites(favorites)
    }

    fun toggleFavorite(id: String) {
        favorites = if (id in favorites) favorites - id else favorites + id
        repo.setFavorites(favorites)
    }

    // ---- import ---------------------------------------------------------------------------
    fun importFile(uri: Uri) {
        message = "Reading file..."
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { TextImporter.extract(ctx, uri) }
            result
                .onSuccess {
                    importedName = it.name
                    importedText = it.text
                    message = "Imported ${it.name}"
                }
                .onFailure { message = it.message ?: "Could not read file" }
        }
    }

    // ---- recording ------------------------------------------------------------------------
    fun startRecording() {
        haltOutput()
        if (recorder.start()) {
            state = AudioState.RECORDING
            message = "Recording..."
        } else {
            state = AudioState.IDLE
            message = "Could not start recording"
        }
    }

    fun stopRecording() {
        if (state != AudioState.RECORDING) return
        val f = recorder.stop()
        state = AudioState.IDLE
        recordings = recorder.list()
        message = if (f != null) "Saved ${f.name}" else "Recording failed"
    }

    fun deleteRecording(file: File) {
        file.delete()
        recordings = recorder.list()
    }

    fun exportRecording(file: File, dest: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    ctx.contentResolver.openOutputStream(dest)?.use { out ->
                        file.inputStream().use { it.copyTo(out) }
                    } ?: error("no stream")
                    true
                }.getOrDefault(false)
            }
            message = if (ok) "Exported ${file.name}" else "Export failed"
        }
    }

    // ---- settings -------------------------------------------------------------------------
    fun update(transform: (PaSettings) -> PaSettings) {
        settings = transform(settings)
        store.save(settings)
    }

    fun setLanguage(lang: AppLang) {
        update { it.copy(lang = lang, voiceName = null) }
        refreshVoices()
    }

    fun setGender(g: VoiceGender) {
        update { it.copy(gender = g, voiceName = null) }
    }

    fun refreshVoices() {
        voices = tts.voicesFor(settings.lang).map {
            VoiceOption(
                it.name,
                if (it.isNetworkConnectionRequired) "${it.name} (needs internet)" else it.name
            )
        }
    }

    fun openTtsSettings() {
        try {
            ctx.startActivity(
                Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e: Exception) {
            message = "Open Android Settings > Text-to-speech manually"
        }
    }

    override fun onCleared() {
        super.onCleared()
        token++
        speechInput.cancel()
        filePlayer.stop()
        if (state == AudioState.RECORDING) recorder.stop()
        tts.shutdown()
    }

    private companion object {
        const val REPEAT_GAP_MS = 1500L
    }
}
