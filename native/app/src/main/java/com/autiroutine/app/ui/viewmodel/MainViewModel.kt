package com.autiroutine.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.autiroutine.app.data.model.*
import com.autiroutine.app.data.prefs.AppSettings
import com.autiroutine.app.data.prefs.SettingsRepository
import com.autiroutine.app.data.repo.AppRepository
import com.autiroutine.app.util.Helpers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AppRepository(application)
    private val prefs = SettingsRepository(application)
    private val ctx = application

    val settings: StateFlow<AppSettings> = repo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val user: StateFlow<UserAccount?> = repo.userByIdFlow().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _activeChildId = MutableStateFlow(-1L)
    val activeChildId: StateFlow<Long> = _activeChildId.asStateFlow()

    private val _celebration = MutableStateFlow<String?>(null)
    val celebration: StateFlow<String?> = _celebration.asStateFlow()

    init {
        viewModelScope.launch {
            settings.map { it.sessionUserId }.distinctUntilChanged().collect { uid ->
                if (uid <= 0L) {
                    _activeChildId.value = -1L
                } else {
                    val kids = repo.children(uid).first()
                    val preferred = settings.first().activeChildId
                    val valid = kids.firstOrNull { it.id == preferred } ?: kids.firstOrNull()
                    _activeChildId.value = valid?.id ?: -1L
                }
            }
        }
    }

    val children = user.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.children(u.id)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeChild: StateFlow<ChildProfile?> = combine(children, _activeChildId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val activities = activeChild.flatMapLatest { child ->
        if (child == null) flowOf(emptyList()) else repo.activities(child.id)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val todayKey = Helpers.todayKey()

    val todayCompletions = activeChild.flatMapLatest { child ->
        if (child == null) flowOf(emptyList()) else repo.completionsForDate(child.id, todayKey)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allCompletions = activeChild.flatMapLatest { child ->
        if (child == null) flowOf(emptyList()) else repo.completionsBetween(child.id, "2000-01-01", "2999-12-31")
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val rewards = activeChild.flatMapLatest { child ->
        if (child == null) flowOf(emptyList()) else repo.rewards(child.id)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val cards = user.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.pictureCards(u.id)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val templates = user.flatMapLatest { u ->
        if (u == null) flowOf(emptyList()) else repo.templates(u.id)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    suspend fun register(fullName: String, email: String, password: String): Result<Unit> {
        val result = repo.register(fullName, email, password)
        if (result.isSuccess) scheduleReminders(result.getOrThrow().id)
        return result.map { Unit }
    }

    suspend fun login(email: String, password: String): Result<Unit> {
        val result = repo.login(email, password)
        if (result.isSuccess) scheduleReminders(result.getOrThrow().id)
        return result.map { Unit }
    }

    fun logout() = viewModelScope.launch {
        com.autiroutine.app.notifications.ReminderScheduler.cancel(ctx)
        repo.logout()
    }

    fun deleteAccount() = viewModelScope.launch {
        com.autiroutine.app.notifications.ReminderScheduler.cancel(ctx)
        val id = settings.first().sessionUserId
        if (id > 0) repo.deleteAccount(id)
    }

    private suspend fun scheduleReminders(userId: Long) {
        val s = settings.first()
        com.autiroutine.app.notifications.ReminderScheduler.scheduleDaily(ctx, s.reminderHour, s.reminderMinute, s.notificationsEnabled)
    }

    fun updateSettings(newSettings: AppSettings) = viewModelScope.launch {
        val old = settings.first()
        prefs.apply {
            setOnboardingDone(newSettings.onboardingDone)
            setSound(newSettings.soundEnabled)
            setVibration(newSettings.vibrationEnabled)
            setNotifications(newSettings.notificationsEnabled)
            setTransitionAlert(newSettings.transitionAlertEnabled)
            setAlertLead(newSettings.alertLeadSeconds)
            setTimerDefault(newSettings.timerDefaultMinutes)
            setTheme(newSettings.themeName)
            setHighContrast(newSettings.highContrast)
            setLargeText(newSettings.largeText)
            setReducedMotion(newSettings.reducedMotion)
            setHideClock(newSettings.hideClockTimes)
            setLanguage(newSettings.language)
            setReminderTime(newSettings.reminderHour, newSettings.reminderMinute)
            setAutoStartNext(newSettings.autoStartNext)
        }
        com.autiroutine.app.notifications.ReminderScheduler.scheduleDaily(
            ctx, newSettings.reminderHour, newSettings.reminderMinute, newSettings.notificationsEnabled
        )
    }

    fun markOnboardingDone() = viewModelScope.launch { prefs.setOnboardingDone(true) }
    fun selectChild(id: Long) = viewModelScope.launch { repo.setActiveChild(id) }
    fun dismissCelebration() { _celebration.value = null }

    fun saveChild(child: ChildProfile) = viewModelScope.launch { repo.saveChild(child) }
    fun deleteChild(child: ChildProfile) = viewModelScope.launch { repo.deleteChild(child) }
    fun saveActivity(activity: ActivityEntity) = viewModelScope.launch { repo.saveActivity(activity) }
    fun deleteActivity(activity: ActivityEntity) = viewModelScope.launch { repo.deleteActivity(activity) }
    fun reorderActivities(ordered: List<ActivityEntity>) = viewModelScope.launch { repo.reorderActivities(ordered) }
    fun saveCard(title: String, description: String, imagePath: String?) = viewModelScope.launch {
        val parentId = settings.first().sessionUserId
        if (parentId > 0) repo.saveCard(PictureCard(parentId = parentId, title = title, description = description, imagePath = imagePath, iconKey = PictureIconKey.CUSTOM.name))
    }
    fun deleteCard(card: PictureCard) = viewModelScope.launch { repo.deleteCard(card) }
    fun saveTemplate(name: String, description: String, activitiesJson: String) = viewModelScope.launch {
        val parentId = settings.first().sessionUserId
        if (parentId > 0) repo.saveTemplate(RoutineTemplate(parentId = parentId, name = name, description = description, icon = "📋", activitiesJson = activitiesJson))
    }
    fun deleteTemplate(template: RoutineTemplate) = viewModelScope.launch { repo.deleteTemplate(template) }
    fun applyTemplate(template: RoutineTemplate) = viewModelScope.launch {
        val child = activeChild.first() ?: return@launch
        repo.applyTemplate(template, child.id)
    }
    fun saveReward(title: String, description: String, starsCost: Int, icon: String) = viewModelScope.launch {
        val child = activeChild.first() ?: return@launch
        repo.saveReward(RewardEntity(parentId = child.parentId, childId = child.id, title = title, description = description, icon = icon, starsCost = starsCost))
    }
    fun deleteReward(reward: RewardEntity) = viewModelScope.launch { repo.deleteReward(reward) }
    fun redeemReward(reward: RewardEntity) = viewModelScope.launch {
        val child = activeChild.first() ?: return@launch
        repo.redeemReward(reward, child).onSuccess { _celebration.value = "🎁 You redeemed ${reward.title}! Enjoy!" }
            .onFailure { _celebration.value = it.message }
    }
    fun completeActivity(activity: ActivityEntity, stepStates: String) = viewModelScope.launch {
        val completion = repo.completeActivity(activity, stepStates)
        if (completion.starsEarned > 0) _celebration.value = "⭐ +${completion.starsEarned} star! Great job finishing ${activity.title}!"
    }
    fun undoCompletion(completion: ActivityCompletion) = viewModelScope.launch { repo.undoCompletion(completion) }
    suspend fun exportBackup() = repo.exportBackupJson()
    suspend fun requestResetCode(email: String) = repo.requestResetCode(email)
    suspend fun resetPassword(email: String, code: String, password: String) = repo.resetPassword(email, code, password)

    private fun AppRepository.userByIdFlow(): Flow<UserAccount?> = settings.map { it.sessionUserId }.distinctUntilChanged().flatMapLatest { id ->
        if (id <= 0L) flowOf(null) else userById(id)
    }
}
