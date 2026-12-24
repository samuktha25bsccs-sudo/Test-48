package com.autiroutine.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore("autiroutine_settings")

data class AppSettings(
    val onboardingDone: Boolean = false,
    val sessionUserId: Long = -1L,
    val activeChildId: Long = -1L,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val transitionAlertEnabled: Boolean = true,
    val alertLeadSeconds: Int = 30,
    val timerDefaultMinutes: Int = 5,
    val themeName: String = "light",
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val reducedMotion: Boolean = false,
    val hideClockTimes: Boolean = false,
    val language: String = "English",
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val autoStartNext: Boolean = false
)

class SettingsRepository(private val context: Context) {
    private object K {
        val ONBOARDING = booleanPreferencesKey("onboarding_done")
        val SESSION = longPreferencesKey("session_user")
        val ACTIVE_CHILD = longPreferencesKey("active_child")
        val SOUND = booleanPreferencesKey("sound")
        val VIBRATION = booleanPreferencesKey("vibration")
        val NOTIFICATIONS = booleanPreferencesKey("notifications")
        val TRANSITION_ALERT = booleanPreferencesKey("transition_alert")
        val ALERT_LEAD = intPreferencesKey("alert_lead")
        val TIMER_MINUTES = intPreferencesKey("timer_minutes")
        val THEME = stringPreferencesKey("theme")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HIDE_CLOCK = booleanPreferencesKey("hide_clock")
        val LANGUAGE = stringPreferencesKey("language")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val AUTO_START_NEXT = booleanPreferencesKey("auto_start_next")
    }

    val settings: Flow<AppSettings> = context.appDataStore.data.map { p ->
        AppSettings(
            onboardingDone = p[K.ONBOARDING] ?: false,
            sessionUserId = p[K.SESSION] ?: -1L,
            activeChildId = p[K.ACTIVE_CHILD] ?: -1L,
            soundEnabled = p[K.SOUND] ?: true,
            vibrationEnabled = p[K.VIBRATION] ?: true,
            notificationsEnabled = p[K.NOTIFICATIONS] ?: true,
            transitionAlertEnabled = p[K.TRANSITION_ALERT] ?: true,
            alertLeadSeconds = p[K.ALERT_LEAD] ?: 30,
            timerDefaultMinutes = p[K.TIMER_MINUTES] ?: 5,
            themeName = p[K.THEME] ?: "light",
            highContrast = p[K.HIGH_CONTRAST] ?: false,
            largeText = p[K.LARGE_TEXT] ?: false,
            reducedMotion = p[K.REDUCED_MOTION] ?: false,
            hideClockTimes = p[K.HIDE_CLOCK] ?: false,
            language = p[K.LANGUAGE] ?: "English",
            reminderHour = p[K.REMINDER_HOUR] ?: 8,
            reminderMinute = p[K.REMINDER_MINUTE] ?: 0,
            autoStartNext = p[K.AUTO_START_NEXT] ?: false
        )
    }

    suspend fun current(): AppSettings = settings.first()

    private suspend fun edit(transform: MutablePreferences.() -> Unit) {
        context.appDataStore.edit(transform)
    }

    suspend fun setOnboardingDone(v: Boolean = true) = edit { this[K.ONBOARDING] = v }
    suspend fun setSession(userId: Long) = edit { this[K.SESSION] = userId }
    suspend fun clearSession() = edit { this[K.SESSION] = -1L }
    suspend fun setActiveChild(id: Long) = edit { this[K.ACTIVE_CHILD] = id }
    suspend fun setSound(v: Boolean) = edit { this[K.SOUND] = v }
    suspend fun setVibration(v: Boolean) = edit { this[K.VIBRATION] = v }
    suspend fun setNotifications(v: Boolean) = edit { this[K.NOTIFICATIONS] = v }
    suspend fun setTransitionAlert(v: Boolean) = edit { this[K.TRANSITION_ALERT] = v }
    suspend fun setAlertLead(seconds: Int) = edit { this[K.ALERT_LEAD] = seconds }
    suspend fun setTimerDefault(minutes: Int) = edit { this[K.TIMER_MINUTES] = minutes }
    suspend fun setTheme(name: String) = edit { this[K.THEME] = name }
    suspend fun setHighContrast(v: Boolean) = edit { this[K.HIGH_CONTRAST] = v }
    suspend fun setLargeText(v: Boolean) = edit { this[K.LARGE_TEXT] = v }
    suspend fun setReducedMotion(v: Boolean) = edit { this[K.REDUCED_MOTION] = v }
    suspend fun setHideClock(v: Boolean) = edit { this[K.HIDE_CLOCK] = v }
    suspend fun setLanguage(v: String) = edit { this[K.LANGUAGE] = v }
    suspend fun setReminderTime(hour: Int, minute: Int) = edit {
        this[K.REMINDER_HOUR] = hour
        this[K.REMINDER_MINUTE] = minute
    }
    suspend fun setAutoStartNext(v: Boolean) = edit { this[K.AUTO_START_NEXT] = v }
}
