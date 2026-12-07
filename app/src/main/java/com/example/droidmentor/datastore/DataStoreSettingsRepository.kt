package com.example.droidmentor.datastore

import androidx.datastore.preferences.core.edit
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.droidmentor.core.repositoriesinterfaces.SettingsRepositoryInterface
import com.example.droidmentor.core.exceptions.UnrecoverablePersistenceException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>
) : SettingsRepositoryInterface {

    //Nome das propriedades no ficheiro, must be private
     companion object {
         private val API_KEY = stringPreferencesKey("api_key")
        private val THEME = stringPreferencesKey("theme")
        private val CHATSIZE = stringPreferencesKey("chatsize")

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

    override val theme: Flow<String?> = preferences.map { preferences ->
        preferences[THEME] ?: "SYSTEM"
    }

    override val chatSize: Flow<Int?> = preferences.map { preferences ->
        preferences[CHATSIZE] ?: "SYSTEM"
    }

    override suspend fun saveTheme(theme: String) {
        edit(errorMessage = "Failed to save Theme") { preferences ->
            preferences[THEME] = theme
        }
    }

    override suspend fun saveAPIKey(apiKey: String) =
        edit(errorMessage = "Failed to save API Key") { preferences ->
            preferences[API_KEY] = apiKey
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