package com.study.barakahfocus.viewmodel

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val ONBOARDING_KEY = booleanPreferencesKey("seen_onboarding")
    private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")

    suspend fun hasSeenOnboarding(): Boolean {
        return context.dataStore.data.map { it[ONBOARDING_KEY] ?: false }.first()
    }

    suspend fun setOnboardingSeen() {
        context.dataStore.edit { it[ONBOARDING_KEY] = true }
    }

    fun isDarkMode(): Boolean {
        // Synchronous read - used only at startup
        return false // Default light
    }
}
