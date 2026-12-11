package com.example.droidmentor.datastore

import androidx.datastore.preferences.core.edit
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.droidmentor.core.repositoriesinterfaces.DataStoreInterface
import com.example.droidmentor.core.exceptions.UnrecoverablePersistenceException
import com.example.droidmentor.core.repositoriesinterfaces.TextSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlin.time.Instant

class DroidMentorDataStore(
    private val dataStore: DataStore<Preferences>
) : DataStoreInterface {

    //Nome das propriedades no ficheiro, must be private
     companion object {
         private val API_KEY = stringPreferencesKey("api_key")
        private val THEME = stringPreferencesKey("theme")
        private val CHATTEXTSIZE = stringPreferencesKey("chatsize")

        private val MODELIMIT = stringPreferencesKey("model_limit")

        val corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
    }

    //Usa isto para fazeres operações sobre o ficheiro
    private val preferences: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException)
            throw UnrecoverablePersistenceException("Failed to read credentials", error)
        throw error
    }

    override val apiKey: Flow<String?> = preferences.map { preferences ->
        preferences[API_KEY]
    }

    override val theme: Flow<String> = preferences.map { preferences ->
        preferences[THEME] ?: "SYSTEM"
    }

    override val chatTextSize: Flow<TextSize> = preferences.map { preferences ->
        preferences[CHATTEXTSIZE]
            ?.let { runCatching { TextSize.valueOf(it) }.getOrNull() }
            ?: TextSize.MEDIUM
    }

    override val modelLimit: Flow<Map<String, Instant>> = preferences.map { preferences ->
        preferences[MODELIMIT]
            ?.let { runCatching { Json.decodeFromString<Map<String, Instant>>(it) }.getOrNull() }
            ?: emptyMap()
    }

    override suspend fun saveTheme(theme: String) {
        edit(errorMessage = "Failed to save theme") { preferences ->
            preferences[THEME] = theme
        }
    }

    override suspend fun saveChatTextSize(size: TextSize) {
        edit(errorMessage = "Failed to save text size") { preferences ->
            preferences[CHATTEXTSIZE] = size.name
        }
    }

    override suspend fun saveAPIKey(apiKey: String) =
        edit(errorMessage = "Failed to save API Key") { preferences ->
            preferences[API_KEY] = apiKey
        }

    override suspend fun deleteAPIKey() =
        edit(errorMessage = "Failed to delete API Key") { preferences ->
            preferences.remove(API_KEY)
        }

    override suspend fun saveModelLimit(limit: Pair<String, Instant>) =
        edit(errorMessage = "Failed to save API Key") { preferences ->
            val current = preferences[MODELIMIT]
                ?.let { runCatching { Json.decodeFromString<Map<String, Instant>>(it) }.getOrNull() }
                .orEmpty()

            preferences[MODELIMIT] = Json.encodeToString(current + limit)
        }

    override suspend fun deleteModelLimit(model: String) =
        edit(errorMessage = "Failed to delete API Key") { preferences ->
            val current = preferences[MODELIMIT]
                ?.let { runCatching { Json.decodeFromString<Map<String, Instant>>(it) }.getOrNull() }
                .orEmpty()

            val updated = current - model
            if (updated.isEmpty()) preferences.remove(MODELIMIT)
            else preferences[MODELIMIT] = Json.encodeToString(updated)
        }

    //Usa para fazer alterações ao file
    private suspend fun edit(errorMessage: String, transform: suspend (MutablePreferences) -> Unit) {
        try {
            dataStore.edit(transform)
        } catch (e: IOException) {
            throw UnrecoverablePersistenceException(errorMessage, e)
        }
    }
}