package com.irontrack.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.irontrack.app.ui.theme.Motion
import com.irontrack.app.ui.theme.accentBrush
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.irontrack.app.R
import com.irontrack.app.data.repo.EntryStatus
import com.irontrack.app.ui.theme.MissedRed
import com.irontrack.app.ui.theme.SuccessGreen
import com.irontrack.app.ui.theme.WarningAmber
import com.irontrack.app.ui.theme.WeekAColor
import com.irontrack.app.ui.theme.WeekBColor

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
fun TextInputDialog(
    title: String,
    initial: String,
    label: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    allowEmpty: Boolean = false,
    singleLine: Boolean = true,
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value, onValueChange = { value = it }, label = { Text(label) }, singleLine = singleLine,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value.trim()) }, enabled = allowEmpty || value.isNotBlank()) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 4.dp, height = 18.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 10.dp))
        trailing?.invoke()
    }
}

/** État vide : pastille avec icône, titre, explication et action facultative, qui apparaissent en douceur. */
@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.FitnessCenter,
    action: (@Composable () -> Unit)? = null,
) {
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn(Motion.enter(Motion.LONG)) + scaleIn(Motion.enter(Motion.LONG), initialScale = 0.94f),
        modifier = modifier,
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.padding(bottom = 8.dp).size(72.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
            Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            action?.let {
                Spacer(Modifier.height(8.dp))
                it()
            }
        }
    }
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier.background(color.copy(alpha = 0.16f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1)
    }
}

@Composable
fun WeekPill(week: String?, modifier: Modifier = Modifier) {
    when (week) {
        "A" -> Pill(stringResource(R.string.week_a), WeekAColor, modifier)
        "B" -> Pill(stringResource(R.string.week_b), WeekBColor, modifier)
        else -> {}
    }
}

fun statusColor(s: EntryStatus): Color = when (s) {
    EntryStatus.COMPLETED -> SuccessGreen
    EntryStatus.PARTIAL -> WarningAmber
    EntryStatus.NOT_DONE, EntryStatus.MISSED -> MissedRed
    EntryStatus.IN_PROGRESS -> WarningAmber
    EntryStatus.TODAY -> Color(0xFFFF6B2C)
    EntryStatus.UPCOMING -> Color(0xFF8E9099)
}

@Composable
fun statusLabel(s: EntryStatus): String = stringResource(
    when (s) {
        EntryStatus.COMPLETED -> R.string.status_completed
        EntryStatus.PARTIAL -> R.string.status_partial
        EntryStatus.NOT_DONE -> R.string.status_not_done
        EntryStatus.MISSED -> R.string.status_missed
        EntryStatus.IN_PROGRESS -> R.string.status_in_progress
        EntryStatus.TODAY -> R.string.status_today
        EntryStatus.UPCOMING -> R.string.status_upcoming
    }
)

@Composable
fun StatusPill(s: EntryStatus, modifier: Modifier = Modifier) = Pill(statusLabel(s), statusColor(s), modifier)

fun workoutStatusToEntry(status: String): EntryStatus = when (status) {
    "COMPLETED" -> EntryStatus.COMPLETED
    "PARTIAL" -> EntryStatus.PARTIAL
    "NOT_DONE" -> EntryStatus.NOT_DONE
    else -> EntryStatus.IN_PROGRESS
}

/** Cellule de valeur cliquable (ouvre une molette). Affiche « — » si non renseignée. */
@Composable
fun ValueCell(
    text: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = NONE,
    highlighted: Boolean = false,
) {
    val shape = RoundedCornerShape(12.dp)
    val background by animateColorAsState(
        if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHighest,
        Motion.standard(), label = "valueCell",
    )
    Box(
        modifier
            .clip(shape)
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text ?: placeholder,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (text == null) FontWeight.Normal else FontWeight.SemiBold,
            color = if (text == null) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
fun SettingRow(title: String, value: String?, onClick: () -> Unit, subtitle: String? = null) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        value?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 12.dp)) }
    }
}

/**
 * Onglets en « pilule » : l'indicateur glisse d'un onglet à l'autre. Remplace les barres d'onglets soulignées.
 */
@Composable
fun PillTabs(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    if (labels.isEmpty()) return
    BoxWithConstraints(
        modifier.fillMaxWidth().height(44.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape).padding(4.dp),
    ) {
        val tabWidth = maxWidth / labels.size
        val offset by animateDpAsState(
            tabWidth * selectedIndex.coerceIn(0, labels.lastIndex),
            spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow), label = "pillTab",
        )
        Box(Modifier.offset(x = offset).width(tabWidth).fillMaxHeight().background(MaterialTheme.colorScheme.primary, CircleShape))
        Row(Modifier.fillMaxSize()) {
            labels.forEachIndexed { i, label ->
                val selected = i == selectedIndex
                val color by animateColorAsState(
                    if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    Motion.standard(), label = "pillTabText",
                )
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(CircleShape)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(i) })
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AutoShrinkText(label, style = MaterialTheme.typography.labelLarge.copy(color = color))
                }
            }
        }
    }
}

/** Anneau de progression animé (ex. séances de la semaine), avec un contenu libre au centre. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp,
    content: @Composable () -> Unit = {},
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), Motion.standard(900), label = "ring")
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val brush = accentBrush()
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            if (animated > 0f) {
                drawArc(brush, -90f, 360f * animated, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        content()
    }
}
