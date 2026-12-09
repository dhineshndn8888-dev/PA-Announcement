package com.paannounce.pro.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri

/** Plays MP3 / WAV / AAC / OGG files through the normal media output (jack, USB, Bluetooth). */
class FilePlayer(private val context: Context) {

    private var player: MediaPlayer? = null
    var onFinished: (() -> Unit)? = null

    fun play(uri: Uri, loop: Boolean, onFail: (String) -> Unit) {
        stop()
        try {
            val m = MediaPlayer()
            player = m
            m.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            m.setDataSource(context, uri)
            m.isLooping = loop
            m.setOnPreparedListener { it.start() }
            m.setOnCompletionListener {
                release()
                onFinished?.invoke()
            }
            m.setOnErrorListener { _, _, _ ->
                release()
                onFail("Cannot play this audio file")
                true
            }
            m.prepareAsync()
        } catch (e: Exception) {
            release()
            onFail("Cannot open audio file")
        }
    }

    fun setLooping(loop: Boolean) {
        try {
            player?.isLooping = loop
        } catch (e: IllegalStateException) {
            // player not ready yet
        }
    }

    fun stop() {
        player?.let {
            try {
                it.stop()
            } catch (e: IllegalStateException) {
                // already stopped / not prepared
            }
        }
        release()
    }

    private fun release() {
        player?.release()
        player = null
    }
}
