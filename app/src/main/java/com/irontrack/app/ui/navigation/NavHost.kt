package com.irontrack.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import com.irontrack.app.ui.theme.Motion
import com.irontrack.app.ui.theme.pressScale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.irontrack.app.R
import com.irontrack.app.ui.components.AutoShrinkText
import com.irontrack.app.importer.SharedImport
import com.irontrack.app.importer.SharedImportHolder
import com.irontrack.app.share.ProgramLinkDialog
import com.irontrack.app.ui.about.AboutScreen
import com.irontrack.app.ui.calendar.CalendarScreen
import com.irontrack.app.ui.exercises.ExerciseLibraryScreen
import com.irontrack.app.ui.home.HomeScreen
import com.irontrack.app.ui.importer.ImportScreen
import com.irontrack.app.ui.programs.ProgramEditorScreen
import com.irontrack.app.ui.programs.ProgramsScreen
import com.irontrack.app.ui.programs.SessionEditorScreen
import com.irontrack.app.ui.settings.SettingsScreen
import com.irontrack.app.ui.stats.BodyMetricScreen
import com.irontrack.app.ui.stats.ExerciseStatsScreen
import com.irontrack.app.ui.stats.StatsScreen
import com.irontrack.app.ui.stats.WorkoutDetailScreen
import com.irontrack.app.ui.workout.WorkoutScreen

object Routes {
    const val HOME = "home"
    const val PROGRAMS = "programs"
    const val CALENDAR = "calendar"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val PROGRAM = "program/{id}"
    const val SESSION = "session/{id}"
    const val WORKOUT = "workout/{id}"
    const val WORKOUT_DETAIL = "workoutDetail/{id}"
    const val EXERCISE_STATS = "exerciseStats/{id}"
    const val EXERCISES = "exercises"
    const val IMPORT = "import"
    const val ABOUT = "about"
    const val BODY_METRIC = "body/{key}"

    fun program(id: Long) = "program/$id"
    fun session(id: Long) = "session/$id"
    fun workout(id: Long) = "workout/$id"
    fun workoutDetail(id: Long) = "workoutDetail/$id"
    fun exerciseStats(id: Long) = "exerciseStats/$id"
    fun bodyMetric(key: String) = "body/$key"
}

private data class Tab(val route: String, val label: Int, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, R.string.nav_home, Icons.Outlined.Home, Icons.Filled.Home),
    Tab(Routes.PROGRAMS, R.string.nav_programs, Icons.Outlined.FitnessCenter, Icons.Filled.FitnessCenter),
    Tab(Routes.CALENDAR, R.string.nav_calendar, Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
    Tab(Routes.STATS, R.string.nav_stats, Icons.Outlined.Insights, Icons.Filled.Insights),
    Tab(Routes.SETTINGS, R.string.nav_settings, Icons.Outlined.Settings, Icons.Filled.Settings),
)

// ---------------------------------------------------------------------------------------------
// Transitions de navigation
//  - entre onglets : fondu enchaîné avec un léger glissement dans le sens de l'onglet choisi ;
//  - vers un écran de détail : le nouvel écran glisse depuis la droite, l'ancien recule (et inversement au retour) ;
//  - séance en cours : elle monte depuis le bas, comme une feuille qu'on ouvre, et redescend à la fermeture.
// ---------------------------------------------------------------------------------------------

private typealias NavScope = AnimatedContentTransitionScope<NavBackStackEntry>

private fun NavBackStackEntry.tabIndex(): Int = tabs.indexOfFirst { it.route == destination.route }
private fun NavBackStackEntry.isWorkout(): Boolean = destination.route == Routes.WORKOUT

/** +1 si l'onglet d'arrivée est à droite de celui de départ, −1 s'il est à gauche, null hors changement d'onglet. */
private fun NavScope.tabDirection(): Int? {
    val from = initialState.tabIndex()
    val to = targetState.tabIndex()
    return if (from >= 0 && to >= 0) (if (to >= from) 1 else -1) else null
}

private fun tabEnter(direction: Int): EnterTransition =
    fadeIn(Motion.enter(Motion.MEDIUM, delay = 60)) + slideInHorizontally(Motion.enter(Motion.MEDIUM, delay = 60)) { direction * it / 14 }

private fun tabExit(direction: Int): ExitTransition =
    fadeOut(Motion.exit(120)) + slideOutHorizontally(Motion.exit(120)) { -direction * it / 14 }

private fun NavScope.forwardEnter(): EnterTransition {
    tabDirection()?.let { return tabEnter(it) }
    return if (targetState.isWorkout()) {
        slideInVertically(Motion.enter(Motion.LONG)) { it / 5 } + fadeIn(Motion.enter(Motion.MEDIUM))
    } else {
        slideInHorizontally(Motion.enter(Motion.LONG)) { it / 4 } + fadeIn(Motion.enter(Motion.MEDIUM))
    }
}

private fun NavScope.forwardExit(): ExitTransition {
    tabDirection()?.let { return tabExit(it) }
    return if (targetState.isWorkout()) {
        fadeOut(Motion.exit()) + scaleOut(Motion.standard(Motion.MEDIUM), targetScale = 0.94f)
    } else {
        fadeOut(Motion.exit()) + slideOutHorizontally(Motion.standard(Motion.MEDIUM)) { -it / 10 }
    }
}

private fun NavScope.backEnter(): EnterTransition {
    tabDirection()?.let { return tabEnter(it) }
    return if (initialState.isWorkout()) {
        fadeIn(Motion.enter(Motion.MEDIUM)) + scaleIn(Motion.enter(Motion.MEDIUM), initialScale = 0.94f)
    } else {
        fadeIn(Motion.enter(Motion.MEDIUM)) + slideInHorizontally(Motion.enter(Motion.MEDIUM)) { -it / 10 }
    }
}

private fun NavScope.backExit(): ExitTransition {
    tabDirection()?.let { return tabExit(it) }
    return if (initialState.isWorkout()) {
        slideOutVertically(Motion.exit(Motion.MEDIUM)) { it / 5 } + fadeOut(Motion.exit(Motion.SHORT))
    } else {
        slideOutHorizontally(Motion.exit(Motion.MEDIUM)) { it / 4 } + fadeOut(Motion.exit(Motion.SHORT))
    }
}

/** Barre de navigation : pastille d'accent qui s'étire derrière l'icône de l'onglet actif, icônes pleines ou en contour. */
@Composable
private fun IronBottomBar(currentRoute: String?, onSelect: (String) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Row(
                Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).height(68.dp).selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val interaction = remember { MutableInteractionSource() }
                    val pillWidth by animateDpAsState(if (selected) 56.dp else 28.dp, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow), label = "navPill")
                    val pillAlpha by animateFloatAsState(if (selected) 1f else 0f, Motion.standard(Motion.SHORT), label = "navPillAlpha")
                    val tint by animateColorAsState(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        Motion.standard(Motion.SHORT), label = "navTint",
                    )
                    Column(
                        Modifier.weight(1f).fillMaxHeight()
                            .selectable(selected = selected, interactionSource = interaction, indication = null, role = Role.Tab, onClick = { onSelect(tab.route) })
                            .pressScale(interaction, 0.9f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(Modifier.height(30.dp), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier.width(pillWidth).height(30.dp)
                                    .graphicsLayer { alpha = pillAlpha }
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f), CircleShape)
                            )
                            Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null, tint = tint, modifier = Modifier.size(23.dp))
                        }
                        Spacer(Modifier.height(4.dp))
                        AutoShrinkText(
                            stringResource(tab.label),
                            modifier = Modifier.padding(horizontal = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(color = tint, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IronTrackNavHost() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    // Avant la première destination connue, la barre est affichée (on démarre toujours sur un onglet).
    val showBar = currentRoute == null || tabs.any { it.route == currentRoute }

    // Contenu partagé vers IronTrack (texte, PDF, image) : ouvrir l'import.
    val shared by SharedImportHolder.pending.collectAsStateWithLifecycle()
    LaunchedEffect(shared) {
        if (shared != null && shared !is SharedImport.ProgramLink && currentRoute != Routes.IMPORT) nav.navigate(Routes.IMPORT)
    }
    // Programme reçu par lien de partage : confirmation puis ouverture du programme importé.
    (shared as? SharedImport.ProgramLink)?.let { link ->
        ProgramLinkDialog(
            link = link.link,
            onClose = { SharedImportHolder.consumeProgramLink() },
            onImported = { id ->
                SharedImportHolder.consumeProgramLink()
                nav.navigateTab(Routes.PROGRAMS)
                nav.navigate(Routes.program(id))
            },
        )
    }

    Scaffold(
        bottomBar = {
            // La barre se replie en douceur quand on entre dans un écran de détail, et revient au retour.
            AnimatedVisibility(
                visible = showBar,
                enter = expandVertically(Motion.enter(Motion.MEDIUM), expandFrom = Alignment.Top) + fadeIn(Motion.enter(Motion.MEDIUM)),
                exit = shrinkVertically(Motion.standard(Motion.MEDIUM), shrinkTowards = Alignment.Top) + fadeOut(Motion.exit()),
            ) {
                IronBottomBar(currentRoute) { nav.navigateTab(it) }
            }
        },
    ) { padding ->
        NavHost(
            nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
            enterTransition = { forwardEnter() },
            exitTransition = { forwardExit() },
            popEnterTransition = { backEnter() },
            popExitTransition = { backExit() },
        ) {
            composable(Routes.HOME) { HomeScreen(nav) }
            composable(Routes.PROGRAMS) { ProgramsScreen(nav) }
            composable(Routes.CALENDAR) { CalendarScreen(nav) }
            composable(Routes.STATS) { StatsScreen(nav) }
            composable(Routes.SETTINGS) { SettingsScreen(nav) }
            composable(Routes.PROGRAM, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                ProgramEditorScreen(nav, it.arguments!!.getLong("id"))
            }
            composable(Routes.SESSION, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                SessionEditorScreen(nav, it.arguments!!.getLong("id"))
            }
            composable(Routes.WORKOUT, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                WorkoutScreen(nav, it.arguments!!.getLong("id"))
            }
            composable(Routes.WORKOUT_DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                WorkoutDetailScreen(nav, it.arguments!!.getLong("id"))
            }
            composable(Routes.EXERCISE_STATS, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                ExerciseStatsScreen(nav, it.arguments!!.getLong("id"))
            }
            composable(Routes.EXERCISES) { ExerciseLibraryScreen(nav) }
            composable(Routes.IMPORT) { ImportScreen(nav) }
            composable(Routes.ABOUT) { AboutScreen(nav) }
            composable(Routes.BODY_METRIC, arguments = listOf(navArgument("key") { type = NavType.StringType })) {
                BodyMetricScreen(nav, it.arguments!!.getString("key").orEmpty())
            }
        }
    }
}

fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
