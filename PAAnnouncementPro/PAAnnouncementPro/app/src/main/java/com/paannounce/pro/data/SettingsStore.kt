package com.paannounce.pro.data

import android.content.Context

class SettingsStore(context: Context) {

    private val p = context.getSharedPreferences("pa_settings", Context.MODE_PRIVATE)

    fun load(): PaSettings = PaSettings(
        gender = runCatching { VoiceGender.valueOf(p.getString("gender", null) ?: "FEMALE") }
            .getOrDefault(VoiceGender.FEMALE),
        voiceName = p.getString("voiceName", null),
        speed = p.getFloat("speed", 0.9f),
        pitch = p.getFloat("pitch", 1.0f),
        darkMode = p.getBoolean("darkMode", true),
        lang = runCatching { AppLang.valueOf(p.getString("lang", null) ?: "ENGLISH") }
            .getOrDefault(AppLang.ENGLISH)
    )

    fun save(s: PaSettings) {
        p.edit()
            .putString("gender", s.gender.name)
            .putString("voiceName", s.voiceName)
            .putFloat("speed", s.speed)
            .putFloat("pitch", s.pitch)
            .putBoolean("darkMode", s.darkMode)
            .putString("lang", s.lang.name)
            .apply()
    }
}
