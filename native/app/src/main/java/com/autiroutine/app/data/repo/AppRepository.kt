package com.autiroutine.app.data.repo

import android.content.Context
import com.autiroutine.app.data.dao.*
import com.autiroutine.app.data.db.AppDatabase
import com.autiroutine.app.data.model.*
import com.autiroutine.app.data.prefs.AppSettings
import com.autiroutine.app.data.prefs.SettingsRepository
import com.autiroutine.app.data.remote.FirebaseSyncAdapter
import com.autiroutine.app.util.Helpers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Offline-first repository: the local Room database is the source of truth, DataStore holds the
 * active session/preferences, and [FirebaseSyncAdapter] mirrors family data to Firebase when the
 * family provides their own google-services.json configuration.
 */
class AppRepository(private val context: Context) {
    private val db = AppDatabase.get(context)
    private val prefs = SettingsRepository(context)
    val sync = FirebaseSyncAdapter(context)

    val settings: Flow<AppSettings> = prefs.settings

    // Auth & session
    suspend fun register(fullName: String, email: String, password: String): Result<UserAccount> = runCatching {
        val cleanEmail = email.trim().lowercase()
        require(db.userDao().byEmail(cleanEmail) == null) { "An account with this email already exists." }
        val salt = Helpers.newSalt()
        val id = db.userDao().insert(
            UserAccount(
                fullName = fullName.trim(),
                email = cleanEmail,
                passwordHash = Helpers.hashPassword(password, salt),
                salt = salt
            )
        )
        val user = db.userDao().byEmail(cleanEmail)!!
        seedBuiltInCards(user.id)
        prefs.setSession(id)
        user
    }

    suspend fun login(email: String, password: String): Result<UserAccount> = runCatching {
        val user = db.userDao().byEmail(email.trim().lowercase())
            ?: throw IllegalArgumentException("No account found for this email. Please register first.")
        val hash = Helpers.hashPassword(password, user.salt)
        require(hash == user.passwordHash) { "Incorrect password. Please try again or reset it." }
        prefs.setSession(user.id)
        user
    }

    suspend fun logout() {
        prefs.clearSession()
        sync.unsubscribe()
    }

    suspend fun currentUser(): UserAccount? {
        val id = prefs.current().sessionUserId
        return if (id > 0) db.userDao().byId(id).first() else null
    }

    fun userById(id: Long): Flow<UserAccount?> = db.userDao().byId(id)

    suspend fun requestResetCode(email: String): Result<String> = runCatching {
        val user = db.userDao().byEmail(email.trim().lowercase())
            ?: throw IllegalArgumentException("No account found for this email.")
        val code = (100000..999999).random().toString()
        db.userDao().setResetCode(user.id, code, System.currentTimeMillis() + 15 * 60_000L)
        code
    }

    suspend fun resetPassword(email: String, code: String, newPassword: String): Result<Unit> = runCatching {
        val user = db.userDao().byEmail(email.trim().lowercase())
            ?: throw IllegalArgumentException("No account found for this email.")
        require(user.resetCode == code.trim() && user.resetCodeExpiry > System.currentTimeMillis()) {
            "Invalid or expired reset code. Request a new one."
        }
        val salt = Helpers.newSalt()
        db.userDao().updatePassword(user.id, Helpers.hashPassword(newPassword, salt), salt)
    }

    suspend fun deleteAccount(userId: Long) {
        val children = db.childDao().byParent(userId).first()
        children.forEach { deleteChild(it) }
        db.pictureCardDao().byParent(userId).first().forEach { db.pictureCardDao().delete(it) }
        db.templateDao().byParent(userId).first().forEach { db.templateDao().delete(it) }
        db.rewardDao().byParent(userId).first().forEach { db.rewardDao().delete(it) }
        db.userDao().delete(userId)
        logout()
    }

    // Picture cards
    suspend fun seedBuiltInCards(parentId: Long) {
        val existing = db.pictureCardDao().byParent(parentId).first()
        if (existing.any { it.isBuiltIn }) return
        listOf(
            PictureCard(parentId = parentId, title = "Waking Up", description = "Time to wake up and stretch", iconKey = PictureIconKey.WAKE_UP.name, isBuiltIn = true),
            PictureCard(parentId = parentId, title = "Brushing Teeth", description = "Take toothbrush, toothpaste, brush, rinse", iconKey = PictureIconKey.BRUSH_TEETH.name, isBuiltIn = true),
            PictureCard(parentId = parentId, title = "Bathing", description = "Get ready for a warm bath", iconKey = PictureIconKey.BATH.name, isBuiltIn = true),
            PictureCard(parentId = parentId, title = "Eating", description = "Sit down and enjoy your meal", iconKey = PictureIconKey.EAT.name, isBuiltIn = true),
            PictureCard(parentId = parentId, title = "Dressing", description = "Pick clothes and get dressed", iconKey = PictureIconKey.DRESS.name, isBuiltIn = true),
            PictureCard(parentId = parentId, title = "Studying", description = "Quiet learning time", iconKey = PictureIconKey.STUDY.name, isBuiltIn = true),
            PictureCard(parentId = parentId, title = "Playing", description = "Fun and free play", iconKey = PictureIconKey.PLAY.name, isBuiltIn = true),
            PictureCard(parentId = parentId, title = "Sleeping", description = "Get ready for a calm night", iconKey = PictureIconKey.SLEEP.name, isBuiltIn = true)
        ).forEach { db.pictureCardDao().insert(it) }
    }

    fun pictureCards(parentId: Long): Flow<List<PictureCard>> = db.pictureCardDao().byParent(parentId)
    suspend fun saveCard(card: PictureCard): Long = db.pictureCardDao().insert(card)
    suspend fun deleteCard(card: PictureCard) = db.pictureCardDao().delete(card)

    // Children
    fun children(parentId: Long): Flow<List<ChildProfile>> = db.childDao().byParent(parentId)
    suspend fun saveChild(child: ChildProfile): Long =
        if (child.id == 0L) db.childDao().insert(child).also { id ->
            createDefaultRewards(child.parentId, id)
            createStarterActivities(id)
        }.also { prefs.setActiveChild(it) }
        else { db.childDao().update(child); child.id }

    suspend fun deleteChild(child: ChildProfile) {
        db.completionDao().deleteForChild(child.id)
        db.activityDao().deleteForChild(child.id)
        db.rewardDao().byChild(child.id).first().forEach { db.rewardDao().delete(it) }
        db.noteDao().byChild(child.id).first().forEach { db.noteDao().delete(it) }
        db.childDao().delete(child)
    }

    suspend fun setActiveChild(id: Long) = prefs.setActiveChild(id)

    private suspend fun createDefaultRewards(parentId: Long, childId: Long) {
        listOf(
            RewardEntity(parentId = parentId, childId = childId, title = "Extra Play Time", description = "10 minutes of favourite play", icon = "🧸", starsCost = 5),
            RewardEntity(parentId = parentId, childId = childId, title = "Favourite Snack", description = "A small treat together", icon = "🍎", starsCost = 8),
            RewardEntity(parentId = parentId, childId = childId, title = "Story Time", description = "Pick any bedtime story", icon = "📖", starsCost = 12),
            RewardEntity(parentId = parentId, childId = childId, title = "Family Outing", description = "A special trip together", icon = "🌳", starsCost = 25)
        ).forEach { db.rewardDao().insert(it) }
    }

    private suspend fun createStarterActivities(childId: Long) {
        val starter = listOf(
            Triple(RoutinePeriod.MORNING, "Waking Up", pictureIconSteps(PictureIconKey.WAKE_UP, "Wake up", "Sit up", "Smile and stretch", "Say good morning")),
            Triple(RoutinePeriod.MORNING, "Brushing Teeth", listOf("🪥:::Take toothbrush", "🧴:::Apply toothpaste", "🦷:::Brush teeth", "💧:::Rinse mouth")),
            Triple(RoutinePeriod.MORNING, "Dressing", pictureIconSteps(PictureIconKey.DRESS, "Pick clothes", "Put on shirt", "Put on pants", "Put on shoes")),
            Triple(RoutinePeriod.MORNING, "Eating", pictureIconSteps(PictureIconKey.EAT, "Wash hands", "Sit at table", "Eat breakfast", "Put plate away")),
            Triple(RoutinePeriod.AFTERNOON, "Studying", pictureIconSteps(PictureIconKey.STUDY, "Open book", "Read one page", "Answer questions", "Put book away")),
            Triple(RoutinePeriod.AFTERNOON, "Playing", pictureIconSteps(PictureIconKey.PLAY, "Choose a toy", "Play together", "Tidy up toys")),
            Triple(RoutinePeriod.EVENING, "Bathing", pictureIconSteps(PictureIconKey.BATH, "Prepare towel", "Turn on water", "Wash and rinse", "Dry off")),
            Triple(RoutinePeriod.EVENING, "Eating", pictureIconSteps(PictureIconKey.EAT, "Wash hands", "Eat dinner", "Clear the table")),
            Triple(RoutinePeriod.NIGHT, "Sleeping", pictureIconSteps(PictureIconKey.SLEEP, "Put on pyjamas", "Brush teeth", "Read a story", "Lights out"))
        )
        starter.forEachIndexed { idx, (period, title, steps) ->
            val key = PictureIconKey.entries.firstOrNull { it.label == title } ?: PictureIconKey.CUSTOM
            db.activityDao().insert(
                ActivityEntity(
                    childId = childId,
                    title = title,
                    description = "Follow the picture steps at your own pace.",
                    iconKey = key.name,
                    period = period.name,
                    durationMinutes = if (title == "Sleeping") 15 else 10,
                    steps = StepCodec.encode(steps.map { s -> if (s is StepItem) s else StepItem("✅", s.toString()) }),
                    orderIndex = idx,
                    transitionAlertSeconds = 30,
                    alertEnabled = true
                )
            )
        }
    }

    private fun pictureIconSteps(key: PictureIconKey, vararg lines: String): List<StepItem> =
        lines.map { StepItem(key.glyph, it) }

    // Activities
    fun activities(childId: Long): Flow<List<ActivityEntity>> = db.activityDao().byChild(childId)
    fun activity(id: Long): Flow<ActivityEntity?> = db.activityDao().byId(id)
    suspend fun saveActivity(activity: ActivityEntity) {
        if (activity.id == 0L) {
            val order = db.activityDao().byChild(activity.childId).first().size
            db.activityDao().insert(activity.copy(orderIndex = order))
        } else db.activityDao().update(activity)
    }
    suspend fun deleteActivity(activity: ActivityEntity) = db.activityDao().delete(activity)
    suspend fun reorderActivities(ordered: List<ActivityEntity>) {
        ordered.forEachIndexed { index, activity -> db.activityDao().setOrder(activity.id, index) }
    }

    // Completions & rewards
    fun completionsForDate(childId: Long, date: String): Flow<List<ActivityCompletion>> =
        db.completionDao().byChildAndDate(childId, date)

    fun completionsBetween(childId: Long, start: String, end: String): Flow<List<ActivityCompletion>> =
        db.completionDao().byChildBetween(childId, start, end)

    suspend fun completeActivity(activity: ActivityEntity, stepStates: String = ""): ActivityCompletion {
        val date = Helpers.todayKey()
        val existing = db.completionDao().findFor(activity.id, activity.childId, date)
        if (existing != null) return existing
        val completion = ActivityCompletion(
            childId = activity.childId,
            activityId = activity.id,
            titleSnapshot = activity.title,
            date = date,
            starsEarned = 1,
            stepStates = stepStates
        )
        db.completionDao().insert(completion)
        db.childDao().adjustStars(activity.childId, completion.starsEarned)
        sync.pushCompletion(completion)
        return completion
    }

    suspend fun undoCompletion(completion: ActivityCompletion) {
        db.completionDao().delete(completion)
        db.childDao().adjustStars(completion.childId, -completion.starsEarned)
    }

    fun rewards(childId: Long): Flow<List<RewardEntity>> = db.rewardDao().byChild(childId)
    suspend fun saveReward(reward: RewardEntity) {
        if (reward.id == 0L) {
            val parentId = db.childDao().byId(reward.childId)?.parentId ?: return
            db.rewardDao().insert(reward.copy(parentId = parentId))
        } else db.rewardDao().update(reward)
    }
    suspend fun deleteReward(reward: RewardEntity) = db.rewardDao().delete(reward)
    suspend fun redeemReward(reward: RewardEntity, child: ChildProfile): Result<Unit> = runCatching {
        require(child.starPoints >= reward.starsCost) { "You need ${reward.starsCost - child.starPoints} more stars for this reward." }
        db.childDao().adjustStars(child.id, -reward.starsCost)
        db.rewardDao().update(reward.copy(redeemedCount = reward.redeemedCount + 1))
    }

    // Reusable routine templates
    fun templates(parentId: Long): Flow<List<RoutineTemplate>> = db.templateDao().byParent(parentId)
    suspend fun saveTemplate(template: RoutineTemplate): Long = db.templateDao().insert(template)
    suspend fun deleteTemplate(template: RoutineTemplate) = db.templateDao().delete(template)

    suspend fun applyTemplate(template: RoutineTemplate, childId: Long) {
        val items = runCatching {
            org.json.JSONArray(template.activitiesJson)
        }.getOrNull() ?: return
        for (i in 0 until items.length()) {
            val obj = items.getJSONObject(i)
            db.activityDao().insert(
                ActivityEntity(
                    childId = childId,
                    title = obj.optString("title", "Activity"),
                    description = obj.optString("description", ""),
                    iconKey = obj.optString("iconKey", PictureIconKey.CUSTOM.name),
                    period = obj.optString("period", RoutinePeriod.MORNING.name),
                    durationMinutes = obj.optInt("durationMinutes", 10),
                    steps = obj.optString("steps", ""),
                    orderIndex = 100 + i,
                    transitionAlertSeconds = 30,
                    alertEnabled = true
                )
            )
        }
    }

    // Notes
    fun notes(childId: Long): Flow<List<CareNote>> = db.noteDao().byChild(childId)
    suspend fun addNote(childId: Long, author: String, text: String) {
        db.noteDao().insert(CareNote(childId = childId, author = author, text = text.trim()))
    }
    suspend fun deleteNote(note: CareNote) = db.noteDao().delete(note)

    suspend fun exportBackupJson(): String {
        val user = currentUser() ?: return "{}"
        val children = children(user.id).first()
        val cards = pictureCards(user.id).first()
        val templates = templates(user.id).first()
        val rewards = rewards(user.id).first()
        val activities = children.flatMap { activities(it.id).first() }
        val completions = children.flatMap { completionsBetween(it.id, "2000-01-01", "2999-12-31").first() }
        return org.json.JSONObject().apply {
            put("app", "Autiroutine")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("children", org.json.JSONArray(children.map { org.json.JSONObject(it.toString()) }))
            put("cards", org.json.JSONArray(cards.map { org.json.JSONObject(it.toString()) }))
        }.toString(2)
    }
}
