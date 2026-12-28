package com.belongi.mobile.feature.auth.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class EmailPreferences @Inject constructor(
    @Named("user_preferences") private val dataStore: DataStore<Preferences>
) {
    suspend fun getRememberedEmail(): String =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences()) else throw exception
            }
            .map { prefs -> prefs[KEY_REMEMBERED_EMAIL].orEmpty() }
            .first()

    suspend fun saveRememberedEmail(email: String) {
        dataStore.edit { prefs ->
            prefs[KEY_REMEMBERED_EMAIL] = email.trim()
        }
    }

    suspend fun clearRememberedEmail() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_REMEMBERED_EMAIL)
        }
    }

    private companion object {
        val KEY_REMEMBERED_EMAIL = stringPreferencesKey("remembered_email")
    }
}
