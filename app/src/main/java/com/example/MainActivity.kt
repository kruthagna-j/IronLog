package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.IronLogRepository
import com.example.data.local.IronLogDatabase
import com.example.data.local.UserPreferencesStore
import com.example.data.remote.CloudRepository
import com.example.domain.FitnessCalculators
import com.example.ui.IronLogViewModel
import com.example.ui.MainTab
import com.example.ui.ModalRoute
import com.example.ui.NotificationHelper
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.*
import com.example.ui.theme.EmeraldPr
import com.example.ui.theme.IronLogTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannels(this)
        setContent {
            IronLogRoot()
        }
    }
}

@Composable
private fun IronLogRoot() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
    var showSignIn by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) showSignIn = false
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null && showSignIn) {
        IronLogTheme(themeMode = "DARK") {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser; showSignIn = false })
        }
    } else {
        val localMode = user == null
        key(user?.uid ?: "local_guest") {
            Box(Modifier.fillMaxSize()) {
                IronLogApp(
                    userId = user?.uid ?: "local_guest",
                    displayName = user?.displayName ?: "Athlete",
                    email = user?.email ?: "",
                    photoUrl = user?.photoUrl?.toString()
                )
                if (localMode && IronLogApplication.isCloudConfigured) {
                    TextButton(
                        onClick = { showSignIn = true },
                        modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(end = 12.dp, top = 4.dp)
                    ) {
                        Text("Sign in for cloud")
                    }
                }
            }
        }
    }
}

@Composable
private fun IronLogApp(
    userId: String,
    displayName: String,
    email: String,
    photoUrl: String?
) {
    val context = LocalContext.current.applicationContext
    val databaseId = remember(context) { context.getString(R.string.firestore_database_id) }

    val vm: IronLogViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                val roomDb = IronLogDatabase.getInstance(context)
                val firestore = FirebaseFirestore.getInstance(databaseId)
                val cloud = CloudRepository(firestore, Firebase.auth)
                val repo = IronLogRepository(roomDb, cloud)
                val prefsStore = UserPreferencesStore(context)
                IronLogViewModel(
                    repo = repo,
                    cloud = cloud,
                    prefsStore = prefsStore,
                    currentUserId = userId,
                    userDisplayName = displayName,
                    userEmail = email,
                    userPhotoUrl = photoUrl
                )
            }
        }
    )

    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val modalStack by vm.modalStack.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
    val livePrAlert by vm.livePrAlert.collectAsStateWithLifecycle()
    val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            vm.clearStatusMessage()
        }
    }

    LaunchedEffect(livePrAlert) {
        livePrAlert?.let { (exerciseName, detail) ->
            NotificationHelper.notifyPrAchieved(context, exerciseName, detail)
            snackbarHostState.showSnackbar("NEW PR! $exerciseName — $detail", duration = SnackbarDuration.Long)
            vm.clearLivePrAlert()
        }
    }

    // Rest timer completion watcher (fires notification even when player is minimized)
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeWorkout?.restTimerEndMs) {
        val endsAt = activeWorkout?.restTimerEndMs ?: 0L
        if (endsAt <= 0L) return@LaunchedEffect
        var notified = false
        while (true) {
            nowMs = System.currentTimeMillis()
            if (nowMs >= endsAt && !notified) {
                notified = true
                if (prefs.restTimerAlerts) {
                    NotificationHelper.notifyRestComplete(
                        context,
                        activeWorkout?.restTimerExerciseName?.ifBlank { "next set" } ?: "next set"
                    )
                }
                vm.clearRestTimer()
                break
            }
            delay(1000L)
        }
    }

    IronLogTheme(themeMode = prefs.themeMode.name) {
        val topModal = modalStack.lastOrNull()

        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            if (topModal != null) {
                when (topModal) {
                    is ModalRoute.ActiveWorkout -> ActiveWorkoutScreen(vm)
                    is ModalRoute.ExerciseDetail -> ExerciseDetailScreen(topModal.exerciseId, vm)
                    is ModalRoute.CreateCustomExercise -> CustomExerciseScreen(topModal.editingId, vm)
                    is ModalRoute.RoutineEditor -> RoutineEditorScreen(topModal.routineId, topModal.initialExerciseIds, vm)
                    is ModalRoute.Calculators -> CalculatorsScreen(vm)
                    is ModalRoute.Programs -> ProgramsScreen(vm)
                    is ModalRoute.Settings -> SettingsScreen(vm)
                    is ModalRoute.Notifications -> NotificationsScreen(vm)
                    is ModalRoute.SessionDetail -> SessionDetailScreen(topModal.sessionId, vm)
                    is ModalRoute.WorkoutComplete -> WorkoutCompleteScreen(topModal.summary, vm)
                    is ModalRoute.PostComments -> PostCommentsScreen(topModal.post, vm)
                }
            } else {
                val navItems = remember {
                    listOf(
                        NavItem(MainTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
                        NavItem(MainTab.WORKOUT, Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
                        NavItem(MainTab.EXERCISES, Icons.Rounded.Search, Icons.Outlined.Search),
                        NavItem(MainTab.PROGRESS, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
                        NavItem(MainTab.SOCIAL, Icons.Rounded.Groups, Icons.Outlined.Groups)
                    )
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 600.dp

                    if (useRail) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
                            ) {
                                Spacer(Modifier.height(12.dp))
                                navItems.forEach { item ->
                                    val selected = selectedTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.tab.label
                                            )
                                        },
                                        label = { Text(item.tab.label, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                Box(modifier = Modifier.weight(1f)) {
                                    MainTabContent(selectedTab, vm)
                                }
                                activeWorkout?.let { workout ->
                                    MiniActiveWorkoutBar(
                                        title = workout.title,
                                        restRemainingSec = ((workout.restTimerEndMs - nowMs) / 1000L).coerceAtLeast(0L),
                                        onResume = { vm.resumeActiveWorkout() }
                                    )
                                }
                            }
                        }
                    } else {
                        Scaffold(
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            bottomBar = {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    activeWorkout?.let { workout ->
                                        MiniActiveWorkoutBar(
                                            title = workout.title,
                                            restRemainingSec = ((workout.restTimerEndMs - nowMs) / 1000L).coerceAtLeast(0L),
                                            onResume = { vm.resumeActiveWorkout() }
                                        )
                                    }
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        tonalElevation = 4.dp
                                    ) {
                                        navItems.forEach { item ->
                                            val selected = selectedTab == item.tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { vm.selectTab(item.tab) },
                                                icon = {
                                                    Icon(
                                                        if (selected) item.selectedIcon else item.unselectedIcon,
                                                        contentDescription = item.tab.label
                                                    )
                                                },
                                                label = { Text(item.tab.label, maxLines = 1) },
                                                modifier = Modifier.testTag("nav_tab_${item.tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = innerPadding.calculateBottomPadding())
                            ) {
                                MainTabContent(selectedTab, vm)
                            }
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = if (topModal == null) 84.dp else 16.dp, start = 16.dp, end = 16.dp)
            )
        }
    }
}

@Composable
private fun MainTabContent(selectedTab: MainTab, vm: IronLogViewModel) {
    Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
        when (tab) {
            MainTab.HOME -> HomeScreen(vm)
            MainTab.WORKOUT -> WorkoutTabScreen(vm)
            MainTab.EXERCISES -> ExerciseLibraryScreen(vm)
            MainTab.PROGRESS -> ProgressTabScreen(vm)
            MainTab.SOCIAL -> SocialTabScreen(vm)
        }
    }
}

@Composable
private fun MiniActiveWorkoutBar(
    title: String,
    restRemainingSec: Long,
    onResume: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onResume)
            .testTag("mini_active_workout_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Resume workout", tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title.ifBlank { "Active Workout" },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
                Text(
                    text = if (restRemainingSec > 0L) {
                        "Rest ${FitnessCalculators.formatDuration(restRemainingSec)} · Tap to resume"
                    } else {
                        "In progress · Tap to resume"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (restRemainingSec > 0L) EmeraldPr else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Icon(Icons.Rounded.ExpandLess, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

private data class NavItem(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)
