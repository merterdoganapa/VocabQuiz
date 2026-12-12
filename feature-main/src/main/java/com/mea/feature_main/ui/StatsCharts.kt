package com.mea.feature_main.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.mea.core_ui.theme.LexiconTheme
import com.mea.feature_main.domain.model.DailyCount
import com.mea.feature_main.domain.model.WeekAccuracy
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** The two series colours; told apart by hue and lightness so they survive colour blindness. */
internal val correctColor: Color
    @Composable get() = LexiconTheme.colors.accentLearn
internal val wrongColor: Color
    @Composable get() = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color(0xFFC98500) else Color(0xFFD97706)

internal fun parseDate(value: String): LocalDate? = runCatching { LocalDate.parse(value) }.getOrNull()

internal fun shortDate(value: String): String =
    parseDate(value)?.format(DateTimeFormatter.ofPattern("d MMM")).orEmpty()

@Composable
private fun axisStyle(): TextStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)

/**
 * Stacked bars per day (right answers below, wrong above) against a dashed daily-goal line. Tapping a day selects it;
 * tapping it again clears the selection.
 */
@Composable
internal fun ActivityBars(
    days: List<DailyCount>,
    goal: Int,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val correct = correctColor
    val wrong = wrongColor
    val track = MaterialTheme.colorScheme.surfaceVariant
    val line = MaterialTheme.colorScheme.outline
    val measurer = rememberTextMeasurer()
    val style = axisStyle()
    val grow = remember(days.size) { Animatable(0f) }
    LaunchedEffect(days.size) { grow.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val current by rememberUpdatedState(selected)
    val max = maxOf(days.maxOfOrNull { it.studied } ?: 0, goal, 1)
    val weekdays = DateTimeFormatter.ofPattern("EEE")

    Canvas(
        modifier.fillMaxWidth().height(180.dp).pointerInput(days.size) {
            detectTapGestures { tap ->
                val index = (tap.x / (size.width.toFloat() / days.size.coerceAtLeast(1))).toInt().coerceIn(0, days.lastIndex.coerceAtLeast(0))
                onSelect(if (current == index) null else index)
            }
        },
    ) {
        if (days.isEmpty()) return@Canvas
        val labelBand = 20.dp.toPx()
        val headroom = 16.dp.toPx()
        val plot = size.height - labelBand - headroom
        val base = headroom + plot
        val slot = size.width / days.size
        val bar = minOf(slot * 0.62f, 28.dp.toPx())
        val gap = 2.dp.toPx()
        val radius = CornerRadius(minOf(4.dp.toPx(), bar / 2))

        days.forEachIndexed { i, day ->
            val x = i * slot + (slot - bar) / 2
            val dim = if (selected != null && selected != i) 0.35f else 1f
            val local = (grow.value * 1.5f - 0.5f * i / days.size).coerceIn(0f, 1f)
            if (day.studied == 0) {
                drawRoundRect(track, Offset(x, base - 3.dp.toPx()), Size(bar, 3.dp.toPx()), CornerRadius(2.dp.toPx()))
                return@forEachIndexed
            }
            val total = plot * day.studied / max * local
            val wrongHeight = if (day.correct + day.wrong == 0) 0f else total * day.wrong / (day.correct + day.wrong)
            val rightHeight = total - wrongHeight
            if (rightHeight > 0f) drawRoundRect(correct.copy(alpha = dim), Offset(x, base - rightHeight), Size(bar, rightHeight), radius)
            if (wrongHeight > gap) {
                drawRoundRect(wrong.copy(alpha = dim), Offset(x, base - total), Size(bar, wrongHeight - gap), radius)
            }
        }

        if (goal > 0) {
            val y = base - plot * goal / max
            drawLine(line, Offset(0f, y), Offset(size.width, y), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())))
        }

        // A week names every day; longer ranges only mark the ends and the middle.
        val marks = if (days.size <= 7) days.indices.toList() else listOf(0, days.size / 2, days.lastIndex)
        marks.forEach { i ->
            val date = parseDate(days[i].date) ?: return@forEach
            val text = measurer.measure(if (days.size <= 7) date.format(weekdays) else shortDate(days[i].date), style)
            val x = (i * slot + slot / 2 - text.size.width / 2).coerceIn(0f, size.width - text.size.width)
            drawText(text, topLeft = Offset(x, base + 4.dp.toPx()))
        }
    }
}

/** Weekly share of right answers as a line over fixed 0 / 50 / 100 gridlines; weeks without answers are skipped. */
@Composable
internal fun AccuracyLine(
    weeks: List<WeekAccuracy>,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val surface = MaterialTheme.colorScheme.surface
    val measurer = rememberTextMeasurer()
    val style = axisStyle()
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(1000, delayMillis = 200, easing = FastOutSlowInEasing)) }
    val current by rememberUpdatedState(selected)

    Canvas(
        modifier.fillMaxWidth().height(150.dp).pointerInput(weeks) {
            detectTapGestures { tap ->
                val left = 36.dp.toPx()
                val step = (size.width - left) / weeks.size.coerceAtLeast(1)
                val index = ((tap.x - left) / step).toInt().coerceIn(0, weeks.lastIndex.coerceAtLeast(0))
                onSelect(if (current == index || weeks.getOrNull(index)?.ratio == null) null else index)
            }
        },
    ) {
        if (weeks.isEmpty()) return@Canvas
        val left = 36.dp.toPx()
        val top = 8.dp.toPx()
        val labelBand = 20.dp.toPx()
        val plot = size.height - labelBand - top
        val step = (size.width - left) / weeks.size
        fun xAt(i: Int) = left + step * i + step / 2
        fun yAt(ratio: Float) = top + plot * (1f - ratio)

        listOf(0f, 0.5f, 1f).forEach { mark ->
            val y = yAt(mark)
            drawLine(grid, Offset(left, y), Offset(size.width, y), 1.dp.toPx())
            val text = measurer.measure("%${(mark * 100).toInt()}", style)
            drawText(text, topLeft = Offset(0f, y - text.size.height / 2))
        }

        val points = weeks.mapIndexedNotNull { i, week -> week.ratio?.let { i to Offset(xAt(i), yAt(it)) } }
        clipRect(right = left + (size.width - left) * reveal.value) {
            if (points.size > 1) {
                val path = Path().apply {
                    moveTo(points.first().second.x, points.first().second.y)
                    points.drop(1).forEach { lineTo(it.second.x, it.second.y) }
                }
                val area = Path().apply {
                    addPath(path)
                    lineTo(points.last().second.x, yAt(0f))
                    lineTo(points.first().second.x, yAt(0f))
                    close()
                }
                drawPath(area, color.copy(alpha = 0.10f))
                drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            points.forEach { (i, point) ->
                val radius = if (i == selected) 7.dp.toPx() else 4.5.dp.toPx()
                drawCircle(surface, radius + 2.dp.toPx(), point)
                drawCircle(color, radius, point)
            }
        }

        listOf(0, weeks.lastIndex).distinct().forEach { i ->
            val text = measurer.measure(shortDate(weeks[i].weekStart), style)
            val x = (xAt(i) - text.size.width / 2).coerceIn(0f, size.width - text.size.width)
            drawText(text, topLeft = Offset(x, top + plot + 6.dp.toPx()))
        }
    }
}

/** A ring split into [fresh] and [due] parts of the learned words. */
@Composable
internal fun MemoryRing(fresh: Int, due: Int, modifier: Modifier = Modifier) {
    val freshColor = correctColor
    val dueColor = wrongColor
    val track = MaterialTheme.colorScheme.surfaceVariant
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(Unit) { sweep.animateTo(1f, tween(1100, delayMillis = 200, easing = FastOutSlowInEasing)) }
    Canvas(modifier.size(132.dp)) {
        val stroke = 16.dp.toPx()
        val inset = Offset(stroke / 2, stroke / 2)
        val arc = Size(size.width - stroke, size.height - stroke)
        drawArc(track, 0f, 360f, false, inset, arc, style = Stroke(stroke))
        val total = fresh + due
        if (total == 0) return@Canvas
        val gapDegrees = if (fresh > 0 && due > 0) 3f else 0f
        val freshSweep = 360f * fresh / total * sweep.value
        drawArc(freshColor, -90f, (freshSweep - gapDegrees).coerceAtLeast(0f), false, inset, arc, style = Stroke(stroke))
        if (due > 0) {
            val dueSweep = (360f * due / total * sweep.value - gapDegrees).coerceAtLeast(0f)
            drawArc(dueColor, -90f + freshSweep, dueSweep, false, inset, arc, style = Stroke(stroke))
        }
    }
}

internal const val HEATMAP_WEEKS = 12

/** Twelve weeks of study days, one column per week starting Monday, with weekday and month labels. */
@Composable
internal fun Heatmap(activeDates: Set<String>, today: LocalDate, modifier: Modifier = Modifier) {
    val active = MaterialTheme.colorScheme.primary
    val idle = MaterialTheme.colorScheme.surfaceVariant
    val ring = MaterialTheme.colorScheme.onSurface
    val measurer = rememberTextMeasurer()
    val style = axisStyle()
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(1200, delayMillis = 200, easing = LinearEasing)) }
    val first = today.minusDays((today.dayOfWeek.value - 1).toLong()).minusWeeks((HEATMAP_WEEKS - 1).toLong())
    val dayName = DateTimeFormatter.ofPattern("EEE")
    val monthName = DateTimeFormatter.ofPattern("MMM")

    Canvas(modifier.fillMaxWidth().height(176.dp)) {
        val left = 32.dp.toPx()
        val top = 18.dp.toPx()
        val gap = 4.dp.toPx()
        val cell = minOf((size.width - left - gap * (HEATMAP_WEEKS - 1)) / HEATMAP_WEEKS, (size.height - top - gap * 6) / 7)
        val pitchX = (size.width - left - cell) / (HEATMAP_WEEKS - 1)
        val pitchY = cell + gap

        listOf(0, 2, 4, 6).forEach { d ->
            val text = measurer.measure(first.plusDays(d.toLong()).format(dayName), style)
            drawText(text, topLeft = Offset(0f, top + d * pitchY + (cell - text.size.height) / 2))
        }
        var month = -1
        var labelEnd = 0f
        for (w in 0 until HEATMAP_WEEKS) {
            val monday = first.plusWeeks(w.toLong())
            if (monday.monthValue != month) {
                month = monday.monthValue
                val text = measurer.measure(monday.format(monthName), style)
                val x = (left + w * pitchX).coerceAtMost(size.width - text.size.width)
                if (x >= labelEnd) {
                    drawText(text, topLeft = Offset(x, 0f))
                    labelEnd = x + text.size.width + gap
                }
            }
            for (d in 0 until 7) {
                val date = monday.plusDays(d.toLong())
                if (date.isAfter(today)) continue
                // A diagonal wave: cells pop in from the oldest corner to today.
                val s = (reveal.value * 2f - (w + d) / (HEATMAP_WEEKS + 7f)).coerceIn(0f, 1f)
                if (s <= 0f) continue
                val side = cell * s
                val at = Offset(left + w * pitchX + (cell - side) / 2, top + d * pitchY + (cell - side) / 2)
                drawRoundRect(if (date.toString() in activeDates) active else idle, at, Size(side, side), CornerRadius(5.dp.toPx()))
                if (date == today) drawRoundRect(ring, at, Size(side, side), CornerRadius(5.dp.toPx()), style = Stroke(1.5.dp.toPx()))
            }
        }
    }
}
