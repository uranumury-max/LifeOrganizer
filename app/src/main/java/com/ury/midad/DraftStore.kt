package com.ury.midad

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray

private val Context.midadDataStore by preferencesDataStore(name = "midad_local")

data class LocalDraft(
    val title: String = "",
    val summary: String = "",
    val chapters: List<String> = emptyList()
)

class DraftStore(context: Context) {
    private val appContext = context.applicationContext
    private object Keys {
        val title = stringPreferencesKey("draft_title")
        val summary = stringPreferencesKey("draft_summary")
        val chapters = stringPreferencesKey("draft_chapters")
    }

    suspend fun read(): LocalDraft {
        val preferences = appContext.midadDataStore.data.first()
        val chapters = runCatching {
            val array = JSONArray(preferences[Keys.chapters] ?: "[]")
            List(array.length()) { index -> array.optString(index) }
        }.getOrDefault(emptyList())

        return LocalDraft(
            title = preferences[Keys.title].orEmpty(),
            summary = preferences[Keys.summary].orEmpty(),
            chapters = chapters
        )
    }

    suspend fun save(draft: LocalDraft) {
        val chaptersJson = JSONArray().apply {
            draft.chapters.forEach { put(it) }
        }.toString()

        appContext.midadDataStore.edit { preferences ->
            preferences[Keys.title] = draft.title
            preferences[Keys.summary] = draft.summary
            preferences[Keys.chapters] = chaptersJson
        }
    }
}
