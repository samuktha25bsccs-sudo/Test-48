package com.autiroutine.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.autiroutine.app.data.model.RoutinePeriod
import com.autiroutine.app.data.model.RoutineTemplate
import com.autiroutine.app.ui.screens.*
import com.autiroutine.app.ui.theme.AppTheme
import com.autiroutine.app.ui.theme.AutiroutineTheme
import com.autiroutine.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val vm: MainViewModel = viewModel()
            val settings by vm.settings.collectAsState()
            AutiroutineTheme(
                themeName = settings.themeName,
                highContrast = settings.highContrast,
                largeText = settings.largeText
            ) {
                Surface(Modifier.fillMaxSize(), color = AppTheme.colors.background) {
                    AutiroutineApp(vm = vm)
                }
            }
        }
    }
}

private object Dest {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val RESET = "reset"
    const val PARENT = "parent"
    const val CHILD_HOME = "child_home"
    const val CHILD_EDITOR = "child_editor?childId={childId}"
    fun childEditor(id: Long? = null) = "child_editor?childId=${id ?: -1L}"
    const val SCHEDULE = "schedule"
    const val ACTIVITY_EDITOR = "activity_editor?activityId={activityId}&period={period}"
    fun activityEditor(id: Long? = null, period: String = "MORNING") =
        "activity_editor?activityId=${id ?: -1L}&period=$period"
    const val ACTIVITY_DETAIL = "activity_detail/{activityId}"
    fun activityDetail(id: Long) = "activity_detail/$id"
    const val TIMER = "timer/{activityId}"
    fun timer(id: Long) = "timer/$id"
    const val LIBRARY = "library"
    const val REWARDS = "rewards"
    const val PROGRESS = "progress"
    const val COMMUNICATION = "communication"
    const val TEMPLATES = "templates"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
}

@Composable
fun AutiroutineApp(vm: MainViewModel) {
    val nav = rememberNavController()
    val settings by vm.settings.collectAsState()
    val user by vm.user.collectAsState()
    val children by vm.children.collectAsState()
    val activeChild by vm.activeChild.collectAsState()
    val activities by vm.activities.collectAsState()
    val todayCompletions by vm.todayCompletions.collectAsState()
    val allCompletions by vm.allCompletions.collectAsState()
    val rewards by vm.rewards.collectAsState()
    val cards by vm.cards.collectAsState()
    val templates by vm.templates.collectAsState()
    val celebration by vm.celebration.collectAsState()

    if (celebration != null) {
        AlertDialog(
            onDismissRequest = vm::dismissCelebration,
            title = { Text("Celebration!") },
            text = { Text(celebration!!) },
            confirmButton = { TextButton(onClick = vm::dismissCelebration) { Text("Yay!") } }
        )
    }

    fun startForSession() {
        val target = if (settings.sessionUserId > 0) Dest.PARENT else Dest.LOGIN
        nav.navigate(target) { popUpTo(Dest.SPLASH) { inclusive = true } }
    }

    NavHost(navController = nav, startDestination = Dest.SPLASH) {
        composable(Dest.SPLASH) {
            SplashScreen(
                reducedMotion = settings.reducedMotion,
                onFinished = {
                    val next = when {
                        !settings.onboardingDone -> Dest.ONBOARDING
                        settings.sessionUserId > 0 -> Dest.PARENT
                        else -> Dest.LOGIN
                    }
                    nav.navigate(next) { popUpTo(Dest.SPLASH) { inclusive = true } }
                }
            )
        }
        composable(Dest.ONBOARDING) {
            OnboardingScreen(onComplete = {
                vm.markOnboardingDone()
                startForSession()
            })
        }
        composable(Dest.LOGIN) {
            LoginScreen(
                onLoggedIn = { nav.navigate(Dest.PARENT) { popUpTo(Dest.LOGIN) { inclusive = true } } },
                onGoRegister = { nav.navigate(Dest.REGISTER) },
                onGoReset = { nav.navigate(Dest.RESET) },
                onBack = { nav.popBackStack() },
                onLogin = vm::login
            )
        }
        composable(Dest.REGISTER) {
            RegisterScreen(
                onRegistered = { nav.navigate(Dest.PARENT) { popUpTo(Dest.REGISTER) { inclusive = true } } },
                onGoLogin = { nav.navigate(Dest.LOGIN) { popUpTo(Dest.REGISTER) { inclusive = true } } },
                onBack = { nav.popBackStack() },
                onRegister = vm::register
            )
        }
        composable(Dest.RESET) {
            ResetPasswordScreen(
                onBack = { nav.popBackStack() },
                onDone = { nav.navigate(Dest.LOGIN) { popUpTo(Dest.RESET) { inclusive = true } } },
                onRequestCode = vm::requestResetCode,
                onReset = vm::resetPassword
            )
        }
        composable(Dest.PARENT) {
            ParentHomeScreen(
                user = user ?: return@composable nav.navigate(Dest.LOGIN) { popUpTo(0) { inclusive = true } },
                children = children,
                activeChild = activeChild,
                activities = activities,
                completions = todayCompletions,
                totalStars = activeChild?.starPoints ?: 0,
                onSelectChild = vm::selectChild,
                onAddChild = { nav.navigate(Dest.childEditor()) },
                onEditChild = { nav.navigate(Dest.childEditor(it.id)) },
                onOpenSchedule = { nav.navigate(Dest.SCHEDULE) },
                onOpenLibrary = { nav.navigate(Dest.LIBRARY) },
                onOpenTemplates = { nav.navigate(Dest.TEMPLATES) },
                onOpenRewards = { nav.navigate(Dest.REWARDS) },
                onOpenProgress = { nav.navigate(Dest.PROGRESS) },
                onOpenCalendar = { nav.navigate(Dest.CALENDAR) },
                onOpenCommunication = { nav.navigate(Dest.COMMUNICATION) },
                onOpenSettings = { nav.navigate(Dest.SETTINGS) },
                onOpenChildMode = { nav.navigate(Dest.CHILD_HOME) },
                onLogout = { vm.logout(); nav.navigate(Dest.LOGIN) { popUpTo(0) { inclusive = true } } }
            )
        }
        composable(Dest.CHILD_HOME) {
            ChildDashboardScreen(
                child = activeChild,
                activities = activities,
                completions = todayCompletions,
                onOpenActivity = { nav.navigate(Dest.activityDetail(it)) },
                onOpenSchedule = { nav.navigate(Dest.SCHEDULE) },
                onOpenRewards = { nav.navigate(Dest.REWARDS) },
                onOpenProgress = { nav.navigate(Dest.PROGRESS) },
                onOpenCommunication = { nav.navigate(Dest.COMMUNICATION) },
                onOpenParent = { nav.popBackStack() }
            )
        }
        composable(Dest.CHILD_EDITOR, arguments = listOf(navArgument("childId") { type = NavType.LongType; defaultValue = -1L })) { back ->
            val id = back.arguments?.getLong("childId") ?: -1L
            ChildEditorScreen(
                existing = children.firstOrNull { it.id == id },
                parentId = settings.sessionUserId,
                onBack = { nav.popBackStack() },
                onSave = { vm.saveChild(it); nav.popBackStack() },
                onDelete = { vm.deleteChild(it); nav.popBackStack() }
            )
        }
        composable(Dest.SCHEDULE) {
            ScheduleScreen(
                activities = activities,
                completions = todayCompletions,
                hideClockTimes = settings.hideClockTimes,
                onBack = { nav.popBackStack() },
                onAdd = { period -> nav.navigate(Dest.activityEditor(null, period)) },
                onEdit = { nav.navigate(Dest.activityEditor(it.id, it.period)) },
                onDelete = vm::deleteActivity,
                onMove = { act, delta ->
                    val sorted = activities.sortedWith(
                        compareBy<com.autiroutine.app.data.model.ActivityEntity> { RoutinePeriod.from(it.period).order }
                            .thenBy { it.orderIndex }.thenBy { it.id }
                    )
                    val periodItems = sorted.filter { it.period == act.period }.toMutableList()
                    val from = periodItems.indexOfFirst { it.id == act.id }
                    val to = from + delta
                    if (from >= 0 && to in periodItems.indices) {
                        val item = periodItems.removeAt(from)
                        periodItems.add(to, item)
                        val map = periodItems.mapIndexed { i, a -> a.id to i }.toMap()
                        vm.reorderActivities(sorted.map { it.copy(orderIndex = map[it.id] ?: it.orderIndex) })
                    }
                },
                onOpenActivity = { nav.navigate(Dest.activityDetail(it)) }
            )
        }
        composable(Dest.ACTIVITY_EDITOR, arguments = listOf(
            navArgument("activityId") { type = NavType.LongType; defaultValue = -1L },
            navArgument("period") { type = NavType.StringType; defaultValue = "MORNING" }
        )) { back ->
            val id = back.arguments?.getLong("activityId") ?: -1L
            val period = back.arguments?.getString("period") ?: RoutinePeriod.MORNING.name
            ActivityEditorScreen(
                existing = activities.firstOrNull { it.id == id },
                childId = activeChild?.id ?: settings.activeChildId,
                defaultPeriod = period,
                cards = cards,
                onBack = { nav.popBackStack() },
                onSave = { vm.saveActivity(it); nav.popBackStack() },
                onDelete = { vm.deleteActivity(it); nav.popBackStack() }
            )
        }
        composable(Dest.ACTIVITY_DETAIL, arguments = listOf(navArgument("activityId") { type = NavType.LongType })) { back ->
            val id = back.arguments?.getLong("activityId") ?: -1L
            val act = activities.firstOrNull { it.id == id }
            val completion = todayCompletions.firstOrNull { it.activityId == id }
            ActivityDetailScreen(
                activity = act,
                isCompleted = completion != null,
                existingStepStates = completion?.stepStates ?: "",
                onBack = { nav.popBackStack() },
                onStartTimer = { nav.navigate(Dest.timer(id)) },
                onDone = { states -> act?.let { vm.completeActivity(it, states) } },
                onUndo = { completion?.let { vm.undoCompletion(it) } },
                onEdit = { nav.navigate(Dest.activityEditor(id, act?.period ?: "MORNING")) }
            )
        }
        composable(Dest.TIMER, arguments = listOf(navArgument("activityId") { type = NavType.LongType })) { back ->
            val id = back.arguments?.getLong("activityId") ?: -1L
            TimerScreen(
                activity = activities.firstOrNull { it.id == id },
                settings = settings,
                onBack = { nav.popBackStack() },
                onComplete = {
                    activities.firstOrNull { it.id == id }?.let { vm.completeActivity(it, "") }
                    nav.popBackStack()
                }
            )
        }
        composable(Dest.LIBRARY) {
            PictureLibraryScreen(
                cards = cards,
                onBack = { nav.popBackStack() },
                onCreateCard = { title, desc, path -> vm.saveCard(title, desc, path) },
                onDeleteCard = vm::deleteCard,
                onUseCard = { nav.navigate(Dest.activityEditor(null, RoutinePeriod.MORNING.name)) }
            )
        }
        composable(Dest.REWARDS) {
            RewardsScreen(
                child = activeChild,
                rewards = rewards,
                totalCompletions = allCompletions.size,
                onBack = { nav.popBackStack() },
                onRedeem = vm::redeemReward,
                onAddReward = vm::saveReward,
                onDeleteReward = vm::deleteReward
            )
        }
        composable(Dest.PROGRESS) {
            ProgressScreen(
                activities = activities,
                completions = allCompletions,
                todayCompletions = todayCompletions,
                totalStars = activeChild?.starPoints ?: 0,
                onBack = { nav.popBackStack() },
                onOpenCalendar = { nav.navigate(Dest.CALENDAR) }
            )
        }
        composable(Dest.COMMUNICATION) {
            CommunicationScreen(soundEnabled = settings.soundEnabled, onBack = { nav.popBackStack() })
        }
        composable(Dest.TEMPLATES) {
            RoutineBuilderScreen(
                templates = templates,
                cards = cards,
                onBack = { nav.popBackStack() },
                onSaveTemplate = vm::saveTemplate,
                onDeleteTemplate = vm::deleteTemplate,
                onApplyTemplate = { t: RoutineTemplate ->
                    vm.applyTemplate(t)
                    nav.navigate(Dest.SCHEDULE) { popUpTo(Dest.PARENT) }
                }
            )
        }
        composable(Dest.CALENDAR) {
            CalendarHistoryScreen(completions = allCompletions, onBack = { nav.popBackStack() })
        }
        composable(Dest.SETTINGS) {
            SettingsScreen(
                settings = settings,
                user = user,
                onBack = { nav.popBackStack() },
                onUpdate = vm::updateSettings,
                onExportBackup = vm::exportBackup,
                onDeleteAccount = { vm.deleteAccount(); nav.navigate(Dest.LOGIN) { popUpTo(0) { inclusive = true } } },
                onGoParent = { nav.navigate(Dest.PARENT) { popUpTo(Dest.PARENT) { inclusive = true } } },
                onLogout = { vm.logout(); nav.navigate(Dest.LOGIN) { popUpTo(0) { inclusive = true } } }
            )
        }
    }
}
