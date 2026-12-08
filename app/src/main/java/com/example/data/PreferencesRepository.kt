package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.basavashreeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "basavashree_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("app_theme_mode")
        val CHECKED_DOCS = stringSetPreferencesKey("checked_document_ids")
    }

    val languageFlow: Flow<AppLanguage> = context.basavashreeDataStore.data.map { prefs ->
        when (prefs[Keys.LANGUAGE]) {
            AppLanguage.KN.name -> AppLanguage.KN
            else -> AppLanguage.EN
        }
    }

    val themeModeFlow: Flow<AppThemeMode> = context.basavashreeDataStore.data.map { prefs ->
        when (prefs[Keys.THEME_MODE]) {
            AppThemeMode.PRO_DARK.name -> AppThemeMode.PRO_DARK
            else -> AppThemeMode.PRO_LIGHT
        }
    }

    val checkedDocumentIdsFlow: Flow<Set<String>> = context.basavashreeDataStore.data.map { prefs ->
        prefs[Keys.CHECKED_DOCS] ?: emptySet()
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.basavashreeDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.name
        }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.basavashreeDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun toggleDocumentChecked(documentId: String) {
        context.basavashreeDataStore.edit { prefs ->
            val current = prefs[Keys.CHECKED_DOCS] ?: emptySet()
            prefs[Keys.CHECKED_DOCS] = if (documentId in current) {
                current - documentId
            } else {
                current + documentId
            }
        }
    }

    suspend fun resetServiceDocuments(documentIds: Collection<String>) {
        context.basavashreeDataStore.edit { prefs ->
            val current = prefs[Keys.CHECKED_DOCS] ?: emptySet()
            prefs[Keys.CHECKED_DOCS] = current - documentIds.toSet()
        }
    }
}
