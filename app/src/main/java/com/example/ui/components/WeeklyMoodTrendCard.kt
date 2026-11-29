package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.JournalEntry
import com.example.data.model.LocalAppLanguage
import com.example.data.model.PracticeMood
import com.example.data.model.tr
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

private enum class TrendMetricMode(val id: String) {
    MOOD("mood"),
    MINDFULNESS("mindfulness");

    fun localizedLabel(language: AppLanguage): String = when (this) {
        MOOD -> language.pick("Stimmung", "Διάθεση", "Mood")
        MINDFULNESS -> language.pick("Achtsamkeit", "Ενσυνειδητότητα", "Mindfulness")
    }
}

private data class WeeklyDayPoint(
    val dayIndex: Int,
    val dayShortLabel: String,
    val fullDateLabel: String,
    val entries: List<JournalEntry>,
    val avgMoodScore: Float?,         // 1f..5f
    val avgMindfulnessScore: Float?,  // 1f..5f
    val dominantMood: PracticeMood?,
)

private fun PracticeMood.toTrendScore(): Float = when (this) {
    PracticeMood.ENERGIZED -> 5.0f
    PracticeMood.PEACEFUL -> 4.4f
    PracticeMood.RELAXED -> 3.8f
    PracticeMood.THOUGHTFUL -> 2.8f
    PracticeMood.TIRED -> 1.8f
}

private fun moodScoreLabel(score: Float, language: AppLanguage): String = when {
    score >= 4.7f -> language.pick("Klar & belebt", "Διαυγής & ζωηρός", "Clear & energized")
    score >= 4.1f -> language.pick("Ruhig & geerdet", "Ήρεμος & γειωμένος", "Calm & grounded")
    score >= 3.4f -> language.pick("Entspannt", "Χαλαρός", "Relaxed")
    score >= 2.4f -> language.pick("Nachdenklich", "Σκεπτικός", "Thoughtful")
    else -> language.pick("Erschöpft, aber da", "Κουρασμένος, αλλά παρών", "Tired, yet present")
}

private fun buildLastSevenDaysSeries(
    entries: List<JournalEntry>,
    language: AppLanguage,
): List<WeeklyDayPoint> {
    val locale = language.javaLocale()
    val dayFormat = SimpleDateFormat("EE", locale)
    val datePattern = when (language) {
        AppLanguage.GERMAN -> "dd. MMM"
        AppLanguage.GREEK -> "dd MMM"
        AppLanguage.ENGLISH -> "MMM dd"
    }
    val dateFormat = SimpleDateFormat(datePattern, locale)

    val cal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val dayBuckets = (6 downTo 0).mapIndexed { index, daysAgo ->
        val startCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
        val startMillis = startCal.timeInMillis
        val endMillis = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis

        val dayEntries = entries.filter { it.createdAtMillis in startMillis until endMillis }
        val avgMood = if (dayEntries.isNotEmpty()) {
            dayEntries.map { it.mood.toTrendScore() }.average().toFloat()
        } else null
        val avgMindfulness = if (dayEntries.isNotEmpty()) {
            dayEntries.map { it.mindfulnessLevel.toFloat() }.average().toFloat()
        } else null
        val dominant = dayEntries
            .groupingBy { it.mood }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key

        val shortDay = dayFormat.format(Date(startMillis))
            .replace(".", "")
            .take(2)
            .replaceFirstChar { it.uppercase(locale) }

        WeeklyDayPoint(
            dayIndex = index,
            dayShortLabel = shortDay,
            fullDateLabel = dateFormat.format(Date(startMillis)),
            entries = dayEntries,
            avgMoodScore = avgMood,
            avgMindfulnessScore = avgMindfulness,
            dominantMood = dominant,
        )
    }
    return dayBuckets
}

@Composable
fun WeeklyMoodTrendCard(
    entries: List<JournalEntry>,
    modifier: Modifier = Modifier,
    onAddReflectionClick: (() -> Unit)? = null,
) {
    val lang = LocalAppLanguage.current
    var metricMode by remember { mutableStateOf(TrendMetricMode.MOOD) }
    val weeklySeries = remember(entries, lang) { buildLastSevenDaysSeries(entries, lang) }
    val recordedDays = remember(weeklySeries) { weeklySeries.filter { it.entries.isNotEmpty() } }
    val weeklyEntryCount = remember(weeklySeries) { weeklySeries.sumOf { it.entries.size } }

    val defaultSelectedDay = remember(weeklySeries) {
        weeklySeries.lastOrNull { it.entries.isNotEmpty() }?.dayIndex ?: 6
    }
    var selectedDayIndex by remember(defaultSelectedDay) { mutableIntStateOf(defaultSelectedDay) }
    val selectedPoint = weeklySeries.getOrElse(selectedDayIndex) { weeklySeries.last() }

    val scores = remember(weeklySeries, metricMode) {
        weeklySeries.map { point ->
            when (metricMode) {
                TrendMetricMode.MOOD -> point.avgMoodScore
                TrendMetricMode.MINDFULNESS -> point.avgMindfulnessScore
            }
        }
    }

    val validScores = remember(scores) { scores.filterNotNull() }
    val weeklyAverage = remember(validScores) {
        if (validScores.isEmpty()) null else validScores.average().toFloat()
    }

    val trendLabel = remember(validScores, lang) {
        if (validScores.size < 2) {
            null
        } else {
            val delta = validScores.last() - validScores.first()
            when {
                delta >= 0.45f -> lang.pick("Aufwärtstrend", "Ανοδική τάση", "Upward trend")
                delta <= -0.45f -> lang.pick("Ruhiger werden", "Πιο ήπιος ρυθμός", "Slowing down")
                else -> lang.pick("Ausgeglichen", "Ισορροπημένη", "Balanced")
            }
        }
    }

    val chartReveal by animateFloatAsState(
        targetValue = if (validScores.isNotEmpty()) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "mood_trend_reveal"
    )

    val lineColor = if (metricMode == TrendMetricMode.MOOD) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.tertiary
    }
    val lineContainer = if (metricMode == TrendMetricMode.MOOD) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_mood_trend_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = lineContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ShowChart,
                            contentDescription = null,
                            tint = lineColor,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Column {
                        Text(
                            text = tr("Wochen-Stimmungstrend", "Εβδομαδιαία τάση διάθεσης", "Weekly Mood Trend"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (weeklyEntryCount == 0) {
                                tr(
                                    de = "Letzte 7 Tage · Aus deinem Tagebuch",
                                    el = "Τελευταίες 7 ημέρες · Από το ημερολόγιό σου",
                                    en = "Last 7 days · From your journal",
                                )
                            } else {
                                lang.pick(
                                    de = "Letzte 7 Tage · $weeklyEntryCount ${if (weeklyEntryCount == 1) "Eintrag" else "Einträge"}",
                                    el = "Τελευταίες 7 ημέρες · $weeklyEntryCount ${if (weeklyEntryCount == 1) "καταχώριση" else "καταχωρίσεις"}",
                                    en = "Last 7 days · $weeklyEntryCount ${if (weeklyEntryCount == 1) "entry" else "entries"}",
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (trendLabel != null) {
                    Surface(
                        shape = CircleShape,
                        color = lineContainer
                    ) {
                        Text(
                            text = trendLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = lineColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Metric Toggle Chips (Mood vs. Mindfulness)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrendMetricMode.entries.forEach { mode ->
                        FilterChip(
                            selected = metricMode == mode,
                            onClick = { metricMode = mode },
                            label = { Text(mode.localizedLabel(lang)) },
                            modifier = Modifier.testTag("mood_trend_mode_${mode.id}")
                        )
                    }
                }
                if (weeklyAverage != null) {
                    Text(
                        text = if (metricMode == TrendMetricMode.MOOD) {
                            "Ø ${moodScoreLabel(weeklyAverage, lang)}"
                        } else {
                            String.format(lang.javaLocale(), "Ø %.1f / 5", weeklyAverage)
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = lineColor
                    )
                }
            }

            if (recordedDays.isEmpty()) {
                // Friendly Empty State with serene dotted preview curve
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                        ) {
                            val previewPoints = listOf(0.55f, 0.42f, 0.48f, 0.32f, 0.36f, 0.25f, 0.22f)
                            val path = Path()
                            val stepX = size.width / (previewPoints.size - 1).coerceAtLeast(1)
                            previewPoints.forEachIndexed { i, yFrac ->
                                val x = i * stepX
                                val y = size.height * yFrac
                                if (i == 0) path.moveTo(x, y)
                                else {
                                    val prevX = (i - 1) * stepX
                                    val prevY = size.height * previewPoints[i - 1]
                                    val ctrlX = (prevX + x) * 0.5f
                                    path.cubicTo(ctrlX, prevY, ctrlX, y, x, y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = lineColor.copy(alpha = 0.35f),
                                style = Stroke(
                                    width = 2.5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                                )
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = tr(
                                    de = "Noch keine Tagebuch-Einträge diese Woche",
                                    el = "Δεν υπάρχουν ακόμη καταχωρίσεις αυτή την εβδομάδα",
                                    en = "No journal entries this week yet",
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = tr(
                                de = "Sobald du nach einer Übung deine Stimmung im Tagebuch festhältst, entsteht hier automatisch dein Wochen-Liniendiagramm.",
                                el = "Μόλις καταγράψεις τη διάθεσή σου μετά από μια άσκηση, θα εμφανιστεί εδώ αυτόματα το εβδομαδιαίο διάγραμμα.",
                                en = "As soon as you log your mood after a session, your weekly line chart will appear here automatically.",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (onAddReflectionClick != null) {
                            FilledTonalButton(
                                onClick = onAddReflectionClick,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("mood_trend_add_entry_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("Reflexion eintragen", "Προσθήκη στοχασμού", "Add reflection"))
                            }
                        }
                    }
                }
            } else {
                // Interactive 7-Day Line Chart Canvas
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Y-Axis Semantic Scale Labels
                            Column(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(140.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                val yLabels = if (metricMode == TrendMetricMode.MOOD) {
                                    when (lang) {
                                        AppLanguage.GERMAN -> listOf("Belebt", "Ruhig", "Mittel", "Müde")
                                        AppLanguage.GREEK -> listOf("Ζωηρός", "Ήρεμος", "Μέτριος", "Κουρ.")
                                        AppLanguage.ENGLISH -> listOf("Bright", "Calm", "Neutral", "Tired")
                                    }
                                } else {
                                    listOf("5 / 5", "4 / 5", "2.5", "1 / 5")
                                }
                                yLabels.forEach { label ->
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }

                            val chartDescription = lang.pick(
                                de = "Liniendiagramm der Stimmungstrends der letzten 7 Tage mit $weeklyEntryCount Einträgen",
                                el = "Γραμμικό διάγραμμα διάθεσης των τελευταίων 7 ημερών με $weeklyEntryCount καταχωρίσεις",
                                en = "Line chart of mood trends over the last 7 days with $weeklyEntryCount entries",
                            )
                            // Line Chart Drawing Surface
                            Canvas(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(144.dp)
                                    .semantics {
                                        contentDescription = chartDescription
                                    }
                                    .testTag("weekly_mood_line_chart_canvas")
                            ) {
                                val padH = 14.dp.toPx()
                                val padTop = 12.dp.toPx()
                                val padBottom = 12.dp.toPx()
                                val chartW = (size.width - padH * 2f).coerceAtLeast(1f)
                                val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)

                                // Horizontal guide lines (4 levels: 1..5)
                                val gridLevels = listOf(1f, 2.33f, 3.66f, 5f)
                                gridLevels.forEach { lvl ->
                                    val normY = 1f - ((lvl - 1f) / 4f)
                                    val y = padTop + normY * chartH
                                    drawLine(
                                        color = outlineColor.copy(alpha = 0.55f),
                                        start = Offset(padH, y),
                                        end = Offset(size.width - padH, y),
                                        strokeWidth = 1.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                                    )
                                }

                                val stepX = chartW / 6f
                                val plotted = mutableListOf<Pair<Int, Offset>>()
                                scores.forEachIndexed { idx, value ->
                                    if (value != null) {
                                        val norm = ((value.coerceIn(1f, 5f) - 1f) / 4f) * chartReveal
                                        val x = padH + idx * stepX
                                        val y = padTop + (1f - norm) * chartH
                                        plotted.add(idx to Offset(x, y))
                                    }
                                }

                                // Smooth Cubic Bezier Curve & Soft Gradient Area Fill
                                if (plotted.size >= 2) {
                                    val linePath = Path().apply {
                                        moveTo(plotted.first().second.x, plotted.first().second.y)
                                        for (i in 1 until plotted.size) {
                                            val prev = plotted[i - 1].second
                                            val curr = plotted[i].second
                                            val ctrlX = (prev.x + curr.x) * 0.5f
                                            cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
                                        }
                                    }

                                    val areaPath = Path().apply {
                                        addPath(linePath)
                                        lineTo(plotted.last().second.x, padTop + chartH)
                                        lineTo(plotted.first().second.x, padTop + chartH)
                                        close()
                                    }

                                    drawPath(
                                        path = areaPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                lineColor.copy(alpha = 0.28f),
                                                Color.Transparent
                                            ),
                                            startY = padTop,
                                            endY = padTop + chartH
                                        )
                                    )

                                    drawPath(
                                        path = linePath,
                                        color = lineColor,
                                        style = Stroke(
                                            width = 3.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }

                                // Subtle hollow baseline dots for days without entries
                                for (i in 0..6) {
                                    if (scores[i] == null) {
                                        val x = padH + i * stepX
                                        drawCircle(
                                            color = outlineColor.copy(alpha = 0.55f),
                                            radius = 3.dp.toPx(),
                                            center = Offset(x, padTop + chartH)
                                        )
                                    }
                                }

                                // Active Data Point Nodes
                                plotted.forEach { (dayIdx, pt) ->
                                    val isSelected = dayIdx == selectedDayIndex
                                    if (isSelected) {
                                        drawLine(
                                            color = lineColor.copy(alpha = 0.28f),
                                            start = Offset(pt.x, pt.y),
                                            end = Offset(pt.x, padTop + chartH),
                                            strokeWidth = 1.5.dp.toPx()
                                        )
                                        drawCircle(
                                            color = lineColor.copy(alpha = 0.22f),
                                            radius = 12.dp.toPx(),
                                            center = pt
                                        )
                                    }
                                    drawCircle(
                                        color = surfaceColor,
                                        radius = if (isSelected) 6.5.dp.toPx() else 5.dp.toPx(),
                                        center = pt
                                    )
                                    drawCircle(
                                        color = lineColor,
                                        radius = if (isSelected) 6.5.dp.toPx() else 5.dp.toPx(),
                                        center = pt,
                                        style = Stroke(width = 2.5.dp.toPx())
                                    )
                                }
                            }
                        }

                        // Interactive Day Selector Row (Mo .. So) aligned under the chart
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 56.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            weeklySeries.forEach { point ->
                                val isSelected = point.dayIndex == selectedDayIndex
                                val hasData = point.entries.isNotEmpty()
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isSelected -> lineContainer
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { selectedDayIndex = point.dayIndex }
                                        .testTag("mood_trend_day_${point.dayIndex}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = point.dayShortLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected || hasData) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = when {
                                                isSelected -> lineColor
                                                hasData -> MaterialTheme.colorScheme.onSurface
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        if (hasData) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(lineColor)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Day Detail Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = lineContainer.copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, lineColor.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = null,
                            tint = lineColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            if (selectedPoint.entries.isEmpty()) {
                                Text(
                                    text = "${selectedPoint.dayShortLabel} · ${selectedPoint.fullDateLabel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = tr(
                                        de = "Für diesen Tag wurde noch kein Tagebucheintrag gespeichert.",
                                        el = "Δεν έχει αποθηκευτεί ακόμη καταχώριση για αυτή την ημέρα.",
                                        en = "No journal entry saved for this day yet.",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                val moodLabel = selectedPoint.dominantMood?.localizedLabel(lang)
                                    ?: tr("Ruhig", "Ήρεμος", "Calm")
                                val avgMind = selectedPoint.avgMindfulnessScore ?: 4f
                                Text(
                                    text = "${selectedPoint.dayShortLabel} · ${selectedPoint.fullDateLabel} · $moodLabel",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val noteSnippet = selectedPoint.entries.firstOrNull { it.note.isNotBlank() }?.note
                                val summaryText = String.format(
                                    lang.javaLocale(),
                                    lang.pick(
                                        de = "Achtsamkeit %.1f/5 · %d %s",
                                        el = "Ενσυνειδητότητα %.1f/5 · %d %s",
                                        en = "Mindfulness %.1f/5 · %d %s",
                                    ),
                                    avgMind,
                                    selectedPoint.entries.size,
                                    if (selectedPoint.entries.size == 1) {
                                        tr("Reflexion", "στοχασμός", "reflection")
                                    } else {
                                        tr("Reflexionen", "στοχασμοί", "reflections")
                                    }
                                )
                                val quotedNote = noteSnippet?.let {
                                    lang.pick("„$it“", "«$it»", "“$it”")
                                }
                                Text(
                                    text = if (quotedNote != null) "$summaryText – $quotedNote" else summaryText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
