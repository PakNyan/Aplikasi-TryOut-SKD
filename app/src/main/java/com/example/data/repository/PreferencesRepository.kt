package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "cat_preferences")

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val CHECKED_MODULE_ITEMS = stringSetPreferencesKey("checked_module_items")
  }

  val themeModeFlow: Flow<ThemeMode> =
    context.dataStore.data.map { prefs -> ThemeMode.fromCode(prefs[Keys.THEME_MODE]) }

  val checkedModuleItemsFlow: Flow<Set<String>> =
    context.dataStore.data.map { prefs -> prefs[Keys.CHECKED_MODULE_ITEMS] ?: emptySet() }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.code }
  }

  suspend fun toggleModuleChecklistItem(itemId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.CHECKED_MODULE_ITEMS] ?: emptySet()
      prefs[Keys.CHECKED_MODULE_ITEMS] =
        if (itemId in current) current - itemId else current + itemId
    }
  }
}
