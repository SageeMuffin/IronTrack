package com.irontrack.app.ui.home

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.irontrack.app.AppContainer
import com.irontrack.app.R
import com.irontrack.app.data.db.SessionFull
import com.irontrack.app.data.db.WorkoutEntity
import com.irontrack.app.data.repo.CalendarEntry
import com.irontrack.app.data.repo.EntryStatus
import com.irontrack.app.data.repo.ScheduleService
import com.irontrack.app.data.repo.ScheduleSnapshot
import com.irontrack.app.ui.Fmt
import com.irontrack.app.ui.appViewModel
import com.irontrack.app.ui.components.AppScaffold
import com.irontrack.app.ui.components.ConfirmDialog
import com.irontrack.app.ui.components.EmptyState
import com.irontrack.app.ui.components.GradientButton
import com.irontrack.app.ui.components.IronCard
import com.irontrack.app.ui.components.ProgressRing
import com.irontrack.app.ui.components.statusColor
import com.irontrack.app.ui.theme.accentBrush
import com.irontrack.app.ui.theme.pressScale
import com.irontrack.app.ui.theme.rememberEntrance
import com.irontrack.app.ui.theme.staggered
import com.irontrack.app.ui.components.StatusPill
import com.irontrack.app.ui.components.WeekPill
import com.irontrack.app.ui.navigation.Routes
import com.irontrack.app.ui.navigation.navigateTab
import com.irontrack.app.ui.workout.PreviousPerformanceText
import com.irontrack.core.util.FrenchFormat
import com.irontrack.core.util.WeekRotation
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HomeState(
    val today: LocalDate = LocalDate.now(),
    val snapshot: ScheduleSnapshot? = null,
    val inProgress: WorkoutEntity? = null,
    val firstDay: java.time.DayOfWeek = java.time.DayOfWeek.MONDAY,
) {
    val todayEntries: List<CalendarEntry> get() = snapshot?.entriesOn(today).orEmpty()
    val nextEntry: CalendarEntry? get() = snapshot?.entries?.firstOrNull { it.date.isAfter(today) && it.status == EntryStatus.UPCOMING }
    val weekEntries: List<CalendarEntry>
        get() {
            val start = WeekRotation.weekStart(today, firstDay)
            return snapshot?.entries.orEmpty().filter { !it.date.isBefore(start) && it.date.isBefore(start.plusDays(7)) && it.session != null }
        }
}

class HomeViewModel(private val c: AppContainer) : ViewModel() {
    private val today = LocalDate.now()
    val state: StateFlow<HomeState> = combine(
        c.schedule.observe(today.minusDays(7), today.plusDays(21)),
        c.workouts.inProgress,
        c.settings.settings,
    ) { snap, inProgress, s -> HomeState(today, snap, inProgress, s.firstDayOfWeek) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeState())

    fun start(entry: CalendarEntry, onStarted: (Long) -> Unit) {
        val sid = entry.session?.session?.id ?: return
        viewModelScope.launch {
            onStarted(c.workouts.startFromSession(sid, entry.originalDate ?: entry.date, entry.week))
        }
    }

    /**
     * Lance une séance choisie librement. Si cette séance est justement prévue aujourd'hui et pas encore
     * commencée, elle est rattachée à cette date du calendrier ; sinon elle est enregistrée comme séance
     * réalisée hors calendrier, à la date du jour.
     */
    fun startSession(s: SessionFull, onStarted: (Long) -> Unit) {
        val st = state.value
        val todayEntry = st.todayEntries.firstOrNull { it.session?.session?.id == s.session.id && it.workout == null }
        if (todayEntry != null) return start(todayEntry, onStarted)
        viewModelScope.launch { onStarted(c.workouts.startFromSession(s.session.id, null, s.session.week)) }
    }
}

@Composable
fun HomeScreen(nav: NavHostController) {
    val vm = appViewModel { HomeViewModel(it) }
    val state by vm.state.collectAsStateWithLifecycle()
    // Démarrage en attente de confirmation (une autre séance est déjà en cours).
    var confirmStart by remember { mutableStateOf<(() -> Unit)?>(null) }
    var picking by remember { mutableStateOf(false) }
    val openWorkout: (Long) -> Unit = { id -> nav.navigate(Routes.workout(id)) }
    fun guarded(action: () -> Unit) { if (state.inProgress != null) confirmStart = action else action() }
    val latest = com.irontrack.app.ui.LocalAppSettings.current.latestKnownVersion
    val updateAvailable = latest?.let { com.irontrack.core.util.SemVer.parse(it) }?.let { it.code > com.irontrack.app.BuildConfig.VERSION_CODE } == true
    val entrance = rememberEntrance()

    AppScaffold(title = stringResource(R.string.app_title)) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Chaque bloc apparaît en cascade à l'ouverture, puis se replace en douceur quand la liste change.
            var position = 0
            fun LazyListScope.block(key: String, content: @Composable () -> Unit) {
                val index = position++
                item(key = key) { Box(Modifier.animateItem().staggered(entrance, index)) { content() } }
            }

            block("header") {
                Column {
                    Text(FrenchFormat.formatLong(state.today), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    state.snapshot?.program?.let { p ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                            Text(p.program.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false))
                            if (p.program.abEnabled) {
                                WeekPill(ScheduleService.currentWeek(p, state.today, state.firstDay).name)
                            }
                        }
                    }
                }
            }
            if (updateAvailable) {
                block("update") {
                    IronCard(Modifier.fillMaxWidth(), onClick = { nav.navigate(Routes.ABOUT) }, containerColor = MaterialTheme.colorScheme.secondaryContainer, outlined = false) {
                        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Outlined.SystemUpdate, contentDescription = null)
                            Text(stringResource(R.string.update_available), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Text(stringResource(R.string.action_view), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            state.inProgress?.let { w ->
                block("in_progress") { InProgressCard(w.name) { nav.navigate(Routes.workout(w.id)) } }
            }
            if (state.snapshot?.program == null && state.snapshot != null) {
                block("no_program") {
                    EmptyState(stringResource(R.string.home_no_program_title), stringResource(R.string.home_no_program_message)) {
                        Button(onClick = { nav.navigateTab(Routes.PROGRAMS) }) { Text(stringResource(R.string.action_create_program)) }
                    }
                }
            }
            val todays = state.todayEntries.filter { it.session != null }
            if (todays.isNotEmpty()) {
                block("today_title") { BlockTitle(stringResource(R.string.home_today)) }
                todays.forEachIndexed { i, e ->
                    block("today_${e.session?.session?.id}_$i") {
                        TodayCard(e, onStart = { guarded { vm.start(e, openWorkout) } }, onOpen = { e.workout?.let { nav.navigate(if (it.status == "IN_PROGRESS") Routes.workout(it.id) else Routes.workoutDetail(it.id)) } })
                    }
                }
            }
            if (isFreeProgram(state.snapshot?.program)) {
                // Programme sans jours attribués : on choisit sa séance quand on veut.
                val p = state.snapshot!!.program!!
                block("free_title") {
                    Column {
                        BlockTitle(stringResource(R.string.home_free_title))
                        Text(stringResource(R.string.home_free_message), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp))
                    }
                }
                startableSessions(p).forEach { s ->
                    block("free_${s.session.id}") {
                        StartSessionCard(s, showWeek = p.program.abEnabled) { guarded { vm.startSession(s, openWorkout) } }
                    }
                }
            } else if (todays.isEmpty() && state.snapshot?.program != null) {
                block("rest_day") {
                    IronCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            IconBadge(Icons.Outlined.NightsStay)
                            Column(Modifier.weight(1f)) {
                                Text(stringResource(R.string.home_rest_day), style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(R.string.home_rest_day_message), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            state.nextEntry?.let { n ->
                block("next") {
                    Column {
                        BlockTitle(stringResource(R.string.home_next_workout), small = true)
                        IronCard(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                DateBadge(n.date)
                                Column(Modifier.weight(1f)) {
                                    Text(n.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        FrenchFormat.capitalize(n.date.format(FrenchFormat.shortDate)) + (n.timeOfDayMinutes?.let { " · " + FrenchFormat.time(it) } ?: ""),
                                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    n.session?.session?.estimatedDurationMinutes?.let {
                                        Text(stringResource(R.string.estimated_duration_value, Fmt.minutes(it)), style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                WeekPill(n.week.takeIf { state.snapshot?.program?.program?.abEnabled == true })
                            }
                        }
                    }
                }
            }
            val program = state.snapshot?.program
            if (program != null && !isFreeProgram(program) && startableSessions(program).isNotEmpty()) {
                block("start_other") {
                    OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.action_start_other_session))
                    }
                }
            }
            val week = state.weekEntries
            if (week.isNotEmpty()) {
                block("week") { WeekProgressCard(week) }
            }
            block("shortcuts") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    ShortcutCard(Icons.Outlined.FitnessCenter, stringResource(R.string.home_my_program), Modifier.weight(1f)) { nav.navigateTab(Routes.PROGRAMS) }
                    ShortcutCard(Icons.Outlined.Insights, stringResource(R.string.home_history), Modifier.weight(1f)) { nav.navigateTab(Routes.STATS) }
                }
            }
        }
    }

    if (picking) {
        state.snapshot?.program?.let { p ->
            SessionPickerDialog(p, onPick = { s -> picking = false; guarded { vm.startSession(s, openWorkout) } }, onDismiss = { picking = false })
        }
    }
    confirmStart?.let { action ->
        ConfirmDialog(
            title = stringResource(R.string.home_already_in_progress_title),
            text = stringResource(R.string.home_already_in_progress_message),
            confirmLabel = stringResource(R.string.action_start_anyway),
            onConfirm = { confirmStart = null; action() },
            onDismiss = { confirmStart = null },
        )
    }
}

@Composable
private fun BlockTitle(text: String, small: Boolean = false) {
    Text(text, style = if (small) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge)
}

/** Pastille ronde teintée contenant une icône. */
@Composable
private fun IconBadge(icon: ImageVector) {
    Box(Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
    }
}

/** Jour et mois abrégé d'une date, dans un carré teinté (prochaine séance). */
@Composable
private fun DateBadge(date: LocalDate) {
    Column(
        Modifier.size(52.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), RoundedCornerShape(16.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(date.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            date.format(java.time.format.DateTimeFormatter.ofPattern("MMM", FrenchFormat.locale)).removeSuffix("."),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1,
        )
    }
}

/** Séance en cours : carte en dégradé d'accent avec un point qui pulse, cliquable pour reprendre. */
@Composable
private fun InProgressCard(name: String, onResume: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f, targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "pulseAlpha",
    )
    val onAccent = MaterialTheme.colorScheme.onPrimary
    Surface(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().pressScale(interaction),
        shape = MaterialTheme.shapes.medium,
        color = Color.Transparent,
        contentColor = onAccent,
        interactionSource = interaction,
    ) {
        Row(
            Modifier.background(accentBrush()).padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(8.dp).graphicsLayer { alpha = pulse }.background(onAccent, CircleShape))
                    Text(stringResource(R.string.home_in_progress), style = MaterialTheme.typography.labelLarge)
                }
                Text(name, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                Text(stringResource(R.string.action_resume_workout), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 2.dp))
            }
            Box(Modifier.size(46.dp).background(onAccent.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

/** Progression de la semaine : anneau animé, résumé, et une pastille par séance prévue (couleur = statut). */
@Composable
private fun WeekProgressCard(week: List<CalendarEntry>) {
    val done = week.count { it.status == EntryStatus.COMPLETED || it.status == EntryStatus.PARTIAL }
    IronCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ProgressRing(progress = done.toFloat() / week.size, modifier = Modifier.size(68.dp)) {
                Text("$done/${week.size}", style = MaterialTheme.typography.titleMedium)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.home_week_progress), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.home_week_progress_value, done, week.size), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    week.take(14).forEach { e -> Box(Modifier.size(width = 18.dp, height = 6.dp).background(statusColor(e.status), CircleShape)) }
                }
            }
        }
    }
}

@Composable
private fun ShortcutCard(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    IronCard(modifier, onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TodayCard(e: CalendarEntry, onStart: () -> Unit, onOpen: () -> Unit) {
    val s = e.session ?: return
    IronCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.session.name, style = MaterialTheme.typography.headlineSmall)
                    val sub = buildList {
                        e.timeOfDayMinutes?.let { add(FrenchFormat.time(it)) }
                        s.session.estimatedDurationMinutes?.let { add(Fmt.minutes(it)) }
                    }.joinToString(" · ")
                    if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (e.status != EntryStatus.TODAY) StatusPill(e.status)
            }
            if (s.exercises.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                s.sortedExercises.forEachIndexed { i, ex ->
                    Row(Modifier.padding(vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(24.dp).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape), contentAlignment = Alignment.Center) {
                            Text((i + 1).toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(Modifier.weight(1f)) {
                            val count = ex.sets.size
                            Text(
                                ex.exercise.name + if (count > 0) " — " + pluralSets(count) else "",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            PreviousPerformanceText(ex.exercise.id, excludeWorkoutId = e.workout?.id ?: -1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            when (e.status) {
                EntryStatus.COMPLETED, EntryStatus.PARTIAL, EntryStatus.IN_PROGRESS ->
                    OutlinedButton(onClick = onOpen, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(stringResource(R.string.action_view_workout)) }
                else -> GradientButton(onClick = onStart, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Text(stringResource(R.string.action_start_workout))
                }
            }
        }
    }
}

@Composable
fun pluralSets(n: Int): String = androidx.compose.ui.res.pluralStringResource(R.plurals.sets_count, n, n)
