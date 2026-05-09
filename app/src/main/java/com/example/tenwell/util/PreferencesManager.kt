package com.example.tenwell.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {
    companion object {
        val CURRENT_USER_ID = stringPreferencesKey("current_user_id")
    }

    suspend fun saveCurrentUserId(userId: String) {
        context.dataStore.edit { preferences ->
            preferences[CURRENT_USER_ID] = userId
        }
    }

    fun getCurrentUserId(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[CURRENT_USER_ID]
        }
    }

    suspend fun clearCurrentUserId() {
        context.dataStore.edit { preferences ->
            preferences.remove(CURRENT_USER_ID)
        }
    }
}
