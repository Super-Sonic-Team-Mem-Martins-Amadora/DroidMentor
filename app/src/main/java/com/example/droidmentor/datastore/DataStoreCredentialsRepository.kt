package com.example.droidmentor.datastore

import androidx.datastore.preferences.core.edit
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.droidmentor.core.repositoriesinterfaces.CredentialsRepositoryInterface
import com.example.droidmentor.database.UnrecoverablePersistenceException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class DataStoreCredentialsRepository(
    private val dataStore: DataStore<Preferences>
) : CredentialsRepositoryInterface {

    //Nome das propriedades no ficheiro, must be private
     companion object {
         private val API_KEY = stringPreferencesKey("api_key")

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