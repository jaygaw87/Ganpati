package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "devotional_settings")

class DevotionalDataStore(private val context: Context) {
    companion object {
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val SELECTED_DEITY = stringPreferencesKey("selected_deity")
    }

    val selectedLanguage: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_LANGUAGE] ?: "en"
    }

    val selectedDeity: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_DEITY] ?: "Lord Ganesha"
    }

    suspend fun saveLanguage(langCode: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_LANGUAGE] = langCode
        }
    }

    suspend fun saveDeity(deityName: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_DEITY] = deityName
        }
    }
}
