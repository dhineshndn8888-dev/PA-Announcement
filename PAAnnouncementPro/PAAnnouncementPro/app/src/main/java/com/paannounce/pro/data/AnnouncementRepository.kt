package com.paannounce.pro.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Stores custom announcements as JSON in app-private storage and favourites in SharedPreferences. */
class AnnouncementRepository(context: Context) {

    private val file = File(context.filesDir, "custom_announcements.json")
    private val prefs = context.getSharedPreferences("pa_favourites", Context.MODE_PRIVATE)

    fun builtIn(): List<Announcement> = BuiltInAnnouncements.all

    fun loadCustom(): List<Announcement> = try {
        if (!file.exists()) {
            emptyList()
        } else {
            val arr = JSONArray(file.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Announcement(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    text = o.getString("text")
                )
            }
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun saveCustom(list: List<Announcement>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(JSONObject().put("id", it.id).put("title", it.title).put("text", it.text))
        }
        file.writeText(arr.toString())
    }

    fun favorites(): Set<String> =
        HashSet(prefs.getStringSet("ids", emptySet()) ?: emptySet())

    fun setFavorites(ids: Set<String>) {
        prefs.edit().putStringSet("ids", HashSet(ids)).apply()
    }
}
