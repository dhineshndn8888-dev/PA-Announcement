package com.paannounce.pro.data

enum class AudioState(val label: String) {
    IDLE("Idle"),
    SPEAKING("Speaking"),
    PLAYING("Playing audio"),
    LISTENING("Listening"),
    RECORDING("Recording")
}

enum class VoiceGender { MALE, FEMALE }

enum class AppLang(val label: String, val tag: String) {
    ENGLISH("English", "en-IN"),
    TAMIL("Tamil", "ta-IN"),
    HINDI("Hindi", "hi-IN")
}

data class PaSettings(
    val gender: VoiceGender = VoiceGender.FEMALE,
    val voiceName: String? = null,
    val speed: Float = 0.9f,
    val pitch: Float = 1.0f,
    val darkMode: Boolean = true,
    val lang: AppLang = AppLang.ENGLISH
)

data class Announcement(
    val id: String,
    val title: String,
    val text: String,
    val builtIn: Boolean = false
)

data class VoiceOption(val name: String, val label: String)
