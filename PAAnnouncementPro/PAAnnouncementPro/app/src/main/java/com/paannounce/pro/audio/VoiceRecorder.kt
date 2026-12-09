package com.paannounce.pro.audio

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Records the microphone to AAC in an .m4a container.
 * (Android's MediaRecorder cannot write MP3 natively; .m4a plays everywhere MP3 does.)
 */
class VoiceRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var current: File? = null

    private val dir: File
        get() = File(context.filesDir, "recordings").apply { mkdirs() }

    fun start(): Boolean {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(dir, "REC_$stamp.m4a")
        @Suppress("DEPRECATION")
        val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
        return try {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(128_000)
            r.setAudioSamplingRate(44_100)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            current = file
            true
        } catch (e: Exception) {
            r.release()
            file.delete()
            false
        }
    }

    /** Returns the saved file, or null if recording failed. */
    fun stop(): File? {
        val r = recorder ?: return null
        recorder = null
        val f = current
        current = null
        return try {
            r.stop()
            r.release()
            f
        } catch (e: Exception) {
            r.release()
            f?.delete()
            null
        }
    }

    fun list(): List<File> =
        dir.listFiles { f -> f.extension.equals("m4a", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
}
