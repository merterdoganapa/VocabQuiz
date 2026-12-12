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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.TextMeasurer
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

/** The next round number at or above [value], so gridlines read as 0 / half / top. */
internal fun axisTop(value: Int): Int =
    listOf(10, 20, 40, 60, 80, 100, 150, 200, 300, 400, 600, 800, 1000).firstOrNull { it >= value }
        ?: ((value + 999) / 1000 * 1000)

/** Space on the left of a chart for its value labels. */
private val AXIS_GUTTER = 34.dp

/** Gridlines at 0, half and [top], each labelled in the gutter. */
private fun DrawScope.grid(
    measurer: TextMeasurer,
    style: TextStyle,
    color: Color,
    left: Float,
    base: Float,
    plot: Float,
    labels: List<String>,
) {
    labels.forEachIndexed { i, label ->
        val y = base - plot * i / (labels.size - 1)
        drawLine(color, Offset(left, y), Offset(size.width, y), 1.dp.toPx())
        val text = measurer.measure(label, style)
        drawText(text, topLeft = Offset(0f, y - text.size.height / 2))
    }
}

/** A column rounded only at its data end, flat on the baseline; [content] paints inside that shape. */
private fun DrawScope.column(x: Float, base: Float, width: Float, height: Float, content: DrawScope.() -> Unit) {
    val corner = CornerRadius(minOf(6.dp.toPx(), width / 2, height))
    val shape = Path().apply {
        addRoundRect(RoundRect(Rect(x, base - height, x + width, base), topLeft = corner, topRight = corner))
    }
    clipPath(shape) { content() }
}

/**
 * Stacked columns per day (right answers below, wrong above) over a value grid and a dashed daily-goal line. A week
 * also prints each day's total. Tapping a day selects it; tapping it again clears the selection.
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
    val track = MaterialTheme.colorScheme.outlineVariant
    val line = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val measurer = rememberTextMeasurer()
    val style = axisStyle()
    val valueStyle = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurface)
    val grow = remember(days.size) { Animatable(0f) }
    LaunchedEffect(days.size) { grow.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val current by rememberUpdatedState(selected)
    val top = axisTop(maxOf(days.maxOfOrNull { it.studied } ?: 0, goal))
    val weekdays = DateTimeFormatter.ofPattern("EEE")

    Canvas(
        modifier.fillMaxWidth().height(200.dp).pointerInput(days.size) {
            detectTapGestures { tap ->
                val left = AXIS_GUTTER.toPx()
                val slot = (size.width - left) / days.size.coerceAtLeast(1)
                val index = ((tap.x - left) / slot).toInt().coerceIn(0, days.lastIndex.coerceAtLeast(0))
                onSelect(if (current == index) null else index)
            }
        },
    ) {
        if (days.isEmpty()) return@Canvas
        val left = AXIS_GUTTER.toPx()
        val labelBand = 22.dp.toPx()
        val headroom = 20.dp.toPx()
        val plot = size.height - labelBand - headroom
        val base = headroom + plot
        val slot = (size.width - left) / days.size
        val bar = minOf(slot * 0.6f, 24.dp.toPx())
        val gap = 2.dp.toPx()

        grid(measurer, style, gridColor, left, base, plot, listOf("0", "${top / 2}", "$top"))
        if (goal > 0) {
            val y = base - plot * goal / top
            drawLine(line, Offset(left, y), Offset(size.width, y), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
        }

        days.forEachIndexed { i, day ->
            val x = left + i * slot + (slot - bar) / 2
            val dim = if (selected != null && selected != i) 0.35f else 1f
            val local = (grow.value * 1.5f - 0.5f * i / days.size).coerceIn(0f, 1f)
            if (day.studied == 0) {
                drawRoundRect(track, Offset(x, base - 2.dp.toPx()), Size(bar, 4.dp.toPx()), CornerRadius(2.dp.toPx()))
                return@forEachIndexed
            }
            val total = plot * day.studied / top * local
            if (total <= 0f) return@forEachIndexed
            val wrongHeight = if (day.correct + day.wrong == 0) 0f else total * day.wrong / (day.correct + day.wrong)
            column(x, base, bar, total) {
                drawRect(correct.copy(alpha = dim), Offset(x, base - total + wrongHeight), Size(bar, total - wrongHeight))
                if (wrongHeight > gap) drawRect(wrong.copy(alpha = dim), Offset(x, base - total), Size(bar, wrongHeight - gap))
            }
            if (days.size <= 7) {
                val value = measurer.measure("${day.studied}", valueStyle)
                drawText(value, topLeft = Offset(x + bar / 2 - value.size.width / 2, base - total - value.size.height - 2.dp.toPx()))
            }
        }

        // A week names every day; longer ranges only mark the ends and the middle.
        val marks = if (days.size <= 7) days.indices.toList() else listOf(0, days.size / 2, days.lastIndex)
        marks.forEach { i ->
            val date = parseDate(days[i].date) ?: return@forEach
            val text = measurer.measure(if (days.size <= 7) date.format(weekdays) else shortDate(days[i].date), style)
            val x = (left + i * slot + slot / 2 - text.size.width / 2).coerceIn(left, size.width - text.size.width)
            drawText(text, topLeft = Offset(x, base + 6.dp.toPx()))
        }
    }
}

/**
 * Weekly share of right answers as columns on a fixed 0-100 scale, so a single week of data already reads properly.
 * The [highlighted] week is drawn solid with its percentage; weeks without answers leave a stub.
 */
@Composable
internal fun AccuracyBars(
    weeks: List<WeekAccuracy>,
    highlighted: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.outlineVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    val measurer = rememberTextMeasurer()
    val style = axisStyle()
    val valueStyle = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurface)
    val grow = remember { Animatable(0f) }
    LaunchedEffect(Unit) { grow.animateTo(1f, tween(900, delayMillis = 200, easing = FastOutSlowInEasing)) }

    Canvas(
        modifier.fillMaxWidth().height(170.dp).pointerInput(weeks) {
            detectTapGestures { tap ->
                val left = AXIS_GUTTER.toPx()
                val slot = (size.width - left) / weeks.size.coerceAtLeast(1)
                val index = ((tap.x - left) / slot).toInt().coerceIn(0, weeks.lastIndex.coerceAtLeast(0))
                if (weeks.getOrNull(index)?.ratio != null) onSelect(index)
            }
        },
    ) {
        if (weeks.isEmpty()) return@Canvas
        val left = AXIS_GUTTER.toPx()
        val labelBand = 22.dp.toPx()
        val headroom = 20.dp.toPx()
        val plot = size.height - labelBand - headroom
        val base = headroom + plot
        val slot = (size.width - left) / weeks.size
        val bar = minOf(slot * 0.6f, 24.dp.toPx())

        grid(measurer, style, gridColor, left, base, plot, listOf("%0", "%50", "%100"))
        weeks.forEachIndexed { i, week ->
            val x = left + i * slot + (slot - bar) / 2
            val ratio = week.ratio
            if (ratio == null) {
                drawRoundRect(track, Offset(x, base - 2.dp.toPx()), Size(bar, 4.dp.toPx()), CornerRadius(2.dp.toPx()))
            } else {
                val height = maxOf(plot * ratio * grow.value, 4.dp.toPx())
                column(x, base, bar, height) {
                    drawRect(color.copy(alpha = if (i == highlighted) 1f else 0.35f), Offset(x, base - height), Size(bar, height))
                }
                if (i == highlighted) {
                    val value = measurer.measure("%${Math.round(ratio * 100)}", valueStyle)
                    val labelX = (x + bar / 2 - value.size.width / 2).coerceIn(left, size.width - value.size.width)
                    drawText(value, topLeft = Offset(labelX, base - height - value.size.height - 2.dp.toPx()))
                }
            }
        }
        // Every other week is dated, counting back from the current one.
        for (i in weeks.lastIndex downTo 0 step 2) {
            val text = measurer.measure(shortDate(weeks[i].weekStart), style)
            val x = (left + i * slot + slot / 2 - text.size.width / 2).coerceIn(left, size.width - text.size.width)
            drawText(text, topLeft = Offset(x, base + 6.dp.toPx()))
        }
    }
}

/** One level's share of learned words as a ring; anything started shows a visible sliver. */
@Composable
internal fun LevelRing(ratio: Float, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(ratio) { sweep.animateTo(ratio, tween(1100, delayMillis = 200, easing = FastOutSlowInEasing)) }
    Canvas(modifier.size(64.dp)) {
        val stroke = 7.dp.toPx()
        val inset = Offset(stroke / 2, stroke / 2)
        val arc = Size(size.width - stroke, size.height - stroke)
        drawArc(track, 0f, 360f, false, inset, arc, style = Stroke(stroke))
        if (ratio > 0f) {
            drawArc(color, -90f, maxOf(360f * sweep.value, 8f), false, inset, arc, style = Stroke(stroke, cap = StrokeCap.Round))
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
