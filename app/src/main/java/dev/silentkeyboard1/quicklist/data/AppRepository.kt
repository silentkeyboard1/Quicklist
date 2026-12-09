package dev.silentkeyboard1.quicklist.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quicklist")

/** Stores the whole [AppData] as one JSON string on the device. No account, no server. */
class AppRepository(private val context: Context) {

    private val key = stringPreferencesKey("app_data")
    private val json = Json { ignoreUnknownKeys = true }

    val data: Flow<AppData> = context.dataStore.data.map { prefs ->
        prefs[key]?.let { raw ->
            runCatching { json.decodeFromString(AppData.serializer(), raw) }.getOrNull()
        } ?: AppData()
    }

    suspend fun update(transform: (AppData) -> AppData) {
        context.dataStore.edit { prefs ->
            val current = prefs[key]?.let { raw ->
                runCatching { json.decodeFromString(AppData.serializer(), raw) }.getOrNull()
            } ?: AppData()
            prefs[key] = json.encodeToString(AppData.serializer(), transform(current))
        }
    }
}
