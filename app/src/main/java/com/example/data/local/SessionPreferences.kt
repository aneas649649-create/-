package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cinema_session")

class SessionPreferences(private val context: Context) {
    private val currentUserIdKey = longPreferencesKey("current_user_id")

    val currentUserId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[currentUserIdKey]
    }

    suspend fun setCurrentUserId(userId: Long?) {
        context.dataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(currentUserIdKey)
            } else {
                prefs[currentUserIdKey] = userId
            }
        }
    }
}
