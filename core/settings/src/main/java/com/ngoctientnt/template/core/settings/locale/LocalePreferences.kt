package com.ngoctientnt.template.core.settings.locale

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ngoctientnt.template.core.common.config.DataStoreNames
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.localeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = DataStoreNames.LOCALE,
)

@Singleton
class LocaleRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val currentLanguage: Flow<AppLanguage> = context.localeDataStore.data.map { preferences ->
        AppLanguage.fromLanguageTag(preferences[LANGUAGE_TAG_KEY])
    }

    suspend fun getLanguage(): AppLanguage {
        return currentLanguage.first()
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.localeDataStore.edit { preferences ->
            if (language.languageTag == null) {
                preferences.remove(LANGUAGE_TAG_KEY)
            } else {
                preferences[LANGUAGE_TAG_KEY] = language.languageTag
            }
        }
    }

    companion object {
        private val LANGUAGE_TAG_KEY = stringPreferencesKey("language_tag")
    }
}
