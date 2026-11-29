package com.irontrack.app.ui.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.irontrack.app.ui.theme.Motion
import com.irontrack.core.util.FrenchFormat

/** Point d'une courbe : x = date (epoch ms), y = valeur. */
data class ChartPoint(val x: Long, val y: Double)

/**
 * Courbe simple et lisible (sans dépendance externe) : tracé lissé, aire en dégradé sous la courbe,
 * dernière valeur mise en avant. La courbe se dessine de gauche à droite à l'affichage.
 */
@Composable
fun LineChart(points: List<ChartPoint>, title: String, unit: String, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val surface = MaterialTheme.colorScheme.surfaceContainer
    Column(modifier) {
        if (points.size < 2) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                if (points.size == 1) "${FrenchFormat.number(points[0].y, 1)} $unit" else "—",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }
        val minY = points.minOf { it.y }
        val maxY = points.maxOf { it.y }
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text("${FrenchFormat.number(minY, 1)} – ${FrenchFormat.number(maxY, 1)} $unit",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${FrenchFormat.number(points.last().y, 1)} $unit", style = MaterialTheme.typography.titleMedium, color = color)
        }
        val reveal = remember { Animatable(0f) }
        LaunchedEffect(points.size) { reveal.animateTo(1f, Motion.standard(900)) }
        Canvas(
            Modifier.fillMaxWidth().padding(top = 8.dp).height(150.dp)
                .semantics { contentDescription = "$title : ${FrenchFormat.number(points.first().y, 1)} → ${FrenchFormat.number(points.last().y, 1)} $unit" }
        ) {
            val pad = 8.dp.toPx()
            val w = size.width - pad * 2
            val h = size.height - pad * 2
            val span = (maxY - minY).takeIf { it > 0 } ?: 1.0
            fun px(i: Int) = pad + w * i / (points.size - 1).toFloat()
            fun py(v: Double) = pad + h - (h * ((v - minY) / span)).toFloat()
            for (k in 0..2) {
                val y = pad + h * k / 2f
                drawLine(grid.copy(alpha = 0.6f), Offset(pad, y), Offset(pad + w, y), strokeWidth = 1f)
            }
            // Tracé lissé : courbes de Bézier dont les poignées restent horizontales (pas de dépassement vertical).
            fun curve() = Path().apply {
                points.forEachIndexed { i, p ->
                    val x = px(i)
                    val y = py(p.y)
                    if (i == 0) {
                        moveTo(x, y)
                    } else {
                        val prevY = py(points[i - 1].y)
                        val mid = (px(i - 1) + x) / 2f
                        cubicTo(mid, prevY, mid, y, x, y)
                    }
                }
            }
            val line = curve()
            val area = curve().apply {
                lineTo(px(points.lastIndex), pad + h)
                lineTo(px(0), pad + h)
                close()
            }
            clipRect(right = pad + w * reveal.value + pad) {
                drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent), startY = pad, endY = pad + h))
                drawPath(line, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                if (points.size <= 24) {
                    points.forEachIndexed { i, p ->
                        drawCircle(surface, 4.5.dp.toPx(), Offset(px(i), py(p.y)))
                        drawCircle(color, 3.dp.toPx(), Offset(px(i), py(p.y)))
                    }
                }
            }
            if (reveal.value >= 1f) {
                val last = Offset(px(points.lastIndex), py(points.last().y))
                drawCircle(color.copy(alpha = 0.25f), 9.dp.toPx(), last)
                drawCircle(color, 5.dp.toPx(), last)
            }
        }
    }
}
