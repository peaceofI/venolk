package com.study.barakahfocus.ui

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore("bf_prefs")

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val ctx: Context
) : ViewModel() {
    private val K_ONBOARDING = booleanPreferencesKey("seen_onboarding")
    private val K_DARK       = booleanPreferencesKey("dark_mode")
    private val K_NAME       = stringPreferencesKey("student_name")
    private val K_FOCUS      = intPreferencesKey("focus_min")
    private val K_SHORT      = intPreferencesKey("short_min")
    private val K_LONG       = intPreferencesKey("long_min")
    private val K_SOUND      = stringPreferencesKey("session_sound")

    suspend fun hasSeenOnboarding() = ctx.dataStore.data.map { it[K_ONBOARDING] ?: false }.first()
    suspend fun setOnboardingSeen() { ctx.dataStore.edit { it[K_ONBOARDING] = true } }
    suspend fun isDarkMode()        = ctx.dataStore.data.map { it[K_DARK] ?: false }.first()
    suspend fun setDarkMode(v: Boolean) { ctx.dataStore.edit { it[K_DARK] = v } }
    suspend fun getStudentName()    = ctx.dataStore.data.map { it[K_NAME] ?: "Student" }.first()
    suspend fun saveStudentName(v: String) { ctx.dataStore.edit { it[K_NAME] = v } }
    suspend fun getFocusMin()       = ctx.dataStore.data.map { it[K_FOCUS] ?: 25 }.first()
    suspend fun getShortMin()       = ctx.dataStore.data.map { it[K_SHORT] ?: 5 }.first()
    suspend fun getLongMin()        = ctx.dataStore.data.map { it[K_LONG] ?: 15 }.first()
    suspend fun getSessionSound()   = ctx.dataStore.data.map { it[K_SOUND] ?: "alarm_chime" }.first()
    suspend fun saveFocusMin(v: Int)   { ctx.dataStore.edit { it[K_FOCUS] = v } }
    suspend fun saveShortMin(v: Int)   { ctx.dataStore.edit { it[K_SHORT] = v } }
    suspend fun saveLongMin(v: Int)    { ctx.dataStore.edit { it[K_LONG] = v } }
    suspend fun saveSessionSound(v: String) { ctx.dataStore.edit { it[K_SOUND] = v } }
}
