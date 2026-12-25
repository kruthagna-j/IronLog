package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.remote.PublicProfileDto
import com.example.data.remote.SocialPostDto
import com.example.domain.FitnessCalculators
import com.example.ui.IronLogViewModel
import com.example.ui.ModalRoute
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricStatCard
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.EmeraldPr
import com.example.ui.theme.MetricStyle
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialTabScreen(vm: IronLogViewModel) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val feed by vm.socialFeed.collectAsStateWithLifecycle()
    val socialError by vm.socialError.collectAsStateWithLifecycle()
    val athletes by vm.publicProfiles.collectAsStateWithLifecycle()
    val following by vm.following.collectAsStateWithLifecycle()
    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val prs by vm.personalRecords.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()

    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val followingIds = remember(following) { following.map { it.targetUserId }.toSet() }

    var selectedSubTab by remember { mutableIntStateOf(0) }
    var showComposeDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var athleteQuery by remember { mutableStateOf("") }
    var postToDelete by remember { mutableStateOf<SocialPostDto?>(null) }

    val totalVolumeKg = remember(sessions) { sessions.sumOf { it.totalVolumeKg } }
    val dateFmt = remember { SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community", style = MaterialTheme.typography.headlineMedium) },
                actions = {
                    IconButton(
                        onClick = { vm.pushModal(ModalRoute.Notifications) },
                        modifier = Modifier.testTag("social_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.coerceAtMost(99).toString()) }
                                }
                            }
                        ) {
                            Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                        }
                    }
                    IconButton(
                        onClick = { vm.pushModal(ModalRoute.Settings) },
                        modifier = Modifier.testTag("social_settings_button")
                    ) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            if (selectedSubTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { showComposeDialog = true },
                    icon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                    text = { Text("Post") },
                    modifier = Modifier.testTag("compose_social_post_fab")
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("Feed") },
                    modifier = Modifier.testTag("social_tab_feed")
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Athletes") },
                    modifier = Modifier.testTag("social_tab_athletes")
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("Profile") },
                    modifier = Modifier.testTag("social_tab_profile")
                )
            }

            when (selectedSubTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (socialError != null) {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = socialError ?: "",
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                        if (feed.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Rounded.Groups,
                                    title = "No public posts yet",
                                    description = "Finish a workout or share a quick milestone to kick off your real community feed.",
                                    actionLabel = "Share Update",
                                    onAction = { showComposeDialog = true }
                                )
                            }
                        } else {
                            items(feed, key = { it.id }) { post ->
                                SocialPostCard(
                                    post = post,
                                    isOwner = post.authorId == vm.currentUserId,
                                    weightUnit = prefs.weightUnit,
                                    dateText = post.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "Just now",
                                    onLike = { vm.togglePostLike(post.id, "FIRE") },
                                    onComment = { vm.pushModal(ModalRoute.PostComments(post)) },
                                    onDelete = { postToDelete = post }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    val filteredAthletes = remember(athletes, athleteQuery, vm.currentUserId) {
                        val q = athleteQuery.trim().lowercase()
                        athletes.filter { a ->
                            a.userId != vm.currentUserId && (
                                q.isEmpty() ||
                                    a.displayName.lowercase().contains(q) ||
                                    a.username.lowercase().contains(q)
                                )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = athleteQuery,
                                onValueChange = { athleteQuery = it },
                                placeholder = { Text("Search athletes by name or @handle") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (athleteQuery.isNotEmpty()) {
                                        IconButton(onClick = { athleteQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("athlete_search_input")
                            )
                        }
                        if (filteredAthletes.isEmpty()) {
                            item {
                                EmptyStatePanel(
                                    icon = Icons.Rounded.PersonSearch,
                                    title = "No athletes found",
                                    description = if (athleteQuery.isBlank()) {
                                        "Public athlete profiles will appear here as lifters join IronLog."
                                    } else {
                                        "Try searching another name or username."
                                    }
                                )
                            }
                        } else {
                            items(filteredAthletes, key = { it.userId }) { athlete ->
                                AthleteRowCard(
                                    athlete = athlete,
                                    isFollowing = athlete.userId in followingIds,
                                    onToggleFollow = { vm.toggleFollow(athlete, athlete.userId in followingIds) }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val photo = userProfile?.photoUrl.orEmpty()
                                        if (photo.isNotBlank()) {
                                            AsyncImage(
                                                model = photo,
                                                contentDescription = "Profile photo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(CircleShape)
                                                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = (userProfile?.displayName ?: "A").take(1).uppercase(),
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = userProfile?.displayName ?: "Athlete",
                                                style = MaterialTheme.typography.titleLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "@${userProfile?.username ?: "athlete"}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "Visibility: ${prefs.profileVisibility}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (!userProfile?.bio.isNullOrBlank()) {
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = userProfile?.bio.orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedButton(
                                            onClick = { showEditProfileDialog = true },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("edit_profile_button")
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Edit Profile")
                                        }
                                        FilledTonalButton(
                                            onClick = { vm.pushModal(ModalRoute.Settings) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("open_settings_from_profile_button")
                                        ) {
                                            Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Settings")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricStatCard(
                                    label = "Workouts",
                                    value = sessions.size.toString(),
                                    accent = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricStatCard(
                                    label = "PRs Hit",
                                    value = prs.size.toString(),
                                    accent = EmeraldPr,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MetricStatCard(
                                    label = "Total Volume",
                                    value = FitnessCalculators.formatVolume(totalVolumeKg, prefs.weightUnit),
                                    accent = AmberWarm,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricStatCard(
                                    label = "Following",
                                    value = following.size.toString(),
                                    accent = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Quick Tools", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        FilledTonalButton(
                                            onClick = { vm.pushModal(ModalRoute.Calculators) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Calculators")
                                        }
                                        FilledTonalButton(
                                            onClick = { vm.pushModal(ModalRoute.Programs) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Programs")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComposeDialog) {
        ComposePostDialog(
            defaultVisibility = prefs.defaultWorkoutVisibility,
            onDismiss = { showComposeDialog = false },
            onSubmit = { type, title, summary, vis ->
                vm.shareQuickPost(type, title, summary, vis)
                showComposeDialog = false
            }
        )
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            initialName = userProfile?.displayName ?: "Athlete",
            initialUsername = userProfile?.username ?: "athlete",
            initialBio = userProfile?.bio.orEmpty(),
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, handle, bio ->
                vm.updateProfile(name, handle, bio)
                showEditProfileDialog = false
            }
        )
    }

    postToDelete?.let { post ->
        AlertDialog(
            onDismissRequest = { postToDelete = null },
            title = { Text("Delete post?") },
            text = { Text("This will remove \"${post.title}\" from the community feed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deleteSocialPost(post.id)
                        postToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { postToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SocialPostCard(
    post: SocialPostDto,
    isOwner: Boolean,
    weightUnit: com.example.domain.WeightUnit,
    dateText: String,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onDelete: () -> Unit
) {
    val typeAccent = when (post.postType) {
        "PR" -> EmeraldPr
        "ROUTINE" -> AmberWarm
        "PROGRESS" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        post.authorName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.authorName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("@${post.authorUsername} · $dateText", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Surface(
                    color = typeAccent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        post.postType,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = typeAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (isOwner) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "Delete post",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(post.title, style = MaterialTheme.typography.titleMedium)
            if (post.summary.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(post.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (post.exerciseSummary.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        post.exerciseSummary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (post.totalSets > 0 || post.totalVolumeKg > 0.0 || post.durationSeconds > 0L) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (post.durationSeconds > 0L) {
                        MiniMetric("Time", FitnessCalculators.formatDuration(post.durationSeconds))
                    }
                    if (post.totalVolumeKg > 0.0) {
                        MiniMetric("Volume", FitnessCalculators.formatVolume(post.totalVolumeKg, weightUnit))
                    }
                    if (post.totalSets > 0L) {
                        MiniMetric("Sets", post.totalSets.toString())
                    }
                    if (post.prCount > 0L) {
                        MiniMetric("PRs", "${post.prCount}", EmeraldPr)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onLike,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("like_post_${post.id}")
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = "React", tint = AmberWarm, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${post.likesCount}")
                }
                Spacer(Modifier.width(8.dp))
                TextButton(
                    onClick = onComment,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("comment_post_${post.id}")
                ) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${post.commentsCount}")
                }
            }
        }
    }
}

@Composable
private fun MiniMetric(label: String, value: String, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MetricStyle.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize), color = color)
    }
}

@Composable
private fun AthleteRowCard(
    athlete: PublicProfileDto,
    isFollowing: Boolean,
    onToggleFollow: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    athlete.displayName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(athlete.displayName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "@${athlete.username} · ${athlete.totalWorkouts} workouts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            if (isFollowing) {
                OutlinedButton(
                    onClick = onToggleFollow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Following")
                }
            } else {
                Button(
                    onClick = onToggleFollow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Follow")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComposePostDialog(
    defaultVisibility: String,
    onDismiss: () -> Unit,
    onSubmit: (type: String, title: String, summary: String, visibility: String) -> Unit
) {
    var postType by remember { mutableStateOf("WORKOUT") }
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(defaultVisibility) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share Update") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("WORKOUT", "PR", "PROGRESS", "ROUTINE").forEach { type ->
                        FilterChip(
                            selected = postType == type,
                            onClick = { postType = type },
                            label = { Text(type) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it.take(1000) },
                    label = { Text("Details (optional)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PUBLIC", "PRIVATE").forEach { vis ->
                        FilterChip(
                            selected = visibility == vis,
                            onClick = { visibility = vis },
                            label = { Text(vis) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(postType, title.trim(), summary.trim(), visibility) },
                enabled = title.isNotBlank()
            ) { Text("Post") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialUsername: String,
    initialBio: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var username by remember { mutableStateOf(initialUsername) }
    var bio by remember { mutableStateOf(initialBio) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.take(40) },
                    label = { Text("Username") },
                    prefix = { Text("@") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(280) },
                    label = { Text("Bio") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), username.trim(), bio.trim()) },
                enabled = name.isNotBlank() && username.trim().length >= 2
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
