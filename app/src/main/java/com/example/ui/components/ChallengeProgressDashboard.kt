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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppLanguage
import com.example.data.model.TaiChiCatalog
import com.example.data.model.UserProgress
import com.example.data.model.tr

private data class WeekMilestone(
    val weekNumber: Int,
    val range: IntRange,
) {
    fun localizedLabel(language: AppLanguage): String = language.pick(
        de = "Woche $weekNumber",
        el = "Εβδ. $weekNumber",
        en = "Week $weekNumber",
    )
}

private val weekMilestones = listOf(
    WeekMilestone(1, 1..7),
    WeekMilestone(2, 8..15),
    WeekMilestone(3, 16..23),
    WeekMilestone(4, 24..30),
)

@Composable
fun ChallengeProgressDashboard(
    progress: UserProgress,
    onDayClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showInteractiveGrid: Boolean = true,
    showWeekMilestones: Boolean = true,
    onStartCurrentDay: (() -> Unit)? = null,
    onOpenFullDashboard: (() -> Unit)? = null,
) {
    val lang = LocalAppLanguage.current
    val activeStyle = progress.styleEnum()
    val currentDay = progress.currentDay.toInt().coerceIn(1, 30)
    val completedSet = remember(progress.completedDays) {
        progress.completedDays.map { it.toInt() }.filter { it in 1..30 }.toSet()
    }
    val completedCount = completedSet.size
    val remainingDays = (30 - completedCount).coerceAtLeast(0)
    val bestStreak = remember(completedSet) { computeLongestStreak(completedSet) }
    val targetFraction = (completedCount / 30f).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "challenge_progress_fraction"
    )
    val percentage = ((completedCount * 100f) / 30f).toInt()
    val currentDayTopic = TaiChiCatalog.dayFocusTopic(currentDay, lang)

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    val motivationText = when {
        completedCount == 0 -> lang.pick(
            de = "Dein erster Schritt beginnt heute – ruhig und ganz in deinem Tempo.",
            el = "Το πρώτο σου βήμα ξεκινά σήμερα — ήρεμα και στον δικό σου ρυθμό.",
            en = "Your first step begins today — calm and at your own pace.",
        )
        completedCount < 10 -> lang.pick(
            de = "Wunderbarer Anfang! Jeder abgeschlossene Tag stärkt deine innere Ruhe.",
            el = "Υπέροχη αρχή! Κάθε ολοκληρωμένη ημέρα δυναμώνει την εσωτερική σου ηρεμία.",
            en = "Wonderful start! Every completed day deepens your inner calm.",
        )
        completedCount < 20 -> lang.pick(
            de = "Starke Beständigkeit – dein Atem und dein Qi fließen immer freier.",
            el = "Υπέροχη συνέπεια — η αναπνοή και το Τσι σου ρέουν όλο και πιο ελεύθερα.",
            en = "Strong consistency — your breath and Qi flow ever more freely.",
        )
        completedCount < 30 -> lang.pick(
            de = "Auf der Zielgeraden! Spüre die gewachsene Gelassenheit in deiner Haltung.",
            el = "Στην τελική ευθεία! Νιώσε τη γαλήνη που έχει ριζώσει στη στάση σου.",
            en = "On the home stretch! Feel the growing serenity in your posture.",
        )
        else -> lang.pick(
            de = "Herzlichen Glückwunsch! Du hast alle 30 Tage des Tai-Chi-Programms gemeistert.",
            el = "Συγχαρητήρια! Ολοκλήρωσες όλες τις 30 ημέρες του προγράμματος Τάι Τσι.",
            en = "Congratulations! You have mastered all 30 days of the Tai Chi program.",
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("challenge_progress_dashboard"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header Row with Circular Progress Ring & Big Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val ringDescription = lang.pick(
                    de = "$percentage Prozent des 30-Tage-Programms abgeschlossen",
                    el = "$percentage τοις εκατό του προγράμματος 30 ημερών ολοκληρώθηκε",
                    en = "$percentage percent of the 30-day program completed",
                )
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .semantics {
                            contentDescription = ringDescription
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 7.5.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        if (animatedFraction > 0f) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(primaryColor, secondaryColor, primaryColor)
                                ),
                                startAngle = -90f,
                                sweepAngle = (360f * animatedFraction).coerceAtLeast(8f),
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$percentage%",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$completedCount/30",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = tr("30-Tage-Dashboard", "Πίνακας 30 ημερών", "30-Day Dashboard"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = lang.pick(
                            de = "$completedCount von 30 Tagen geschafft",
                            el = "$completedCount από 30 ημέρες ολοκληρώθηκαν",
                            en = "$completedCount of 30 days completed",
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = lang.pick(
                            de = "Stil: ${activeStyle.localizedName(lang)}",
                            el = "Στυλ: ${activeStyle.localizedName(lang)}",
                            en = "Style: ${activeStyle.localizedName(lang)}",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Prominent Custom Animated 30-Day Progress Bar with Milestone Markers
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Programm-Fortschritt", "Πρόοδος προγράμματος", "Program progress"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (completedCount == 30) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        ) {
                            Text(
                                text = if (remainingDays == 0) {
                                    tr("Ziel erreicht", "Ο στόχος επετεύχθη", "Goal reached")
                                } else {
                                    lang.pick(
                                        de = "Noch $remainingDays ${if (remainingDays == 1) "Tag" else "Tage"}",
                                        el = "Απομένουν $remainingDays ${if (remainingDays == 1) "ημέρα" else "ημέρες"}",
                                        en = "$remainingDays ${if (remainingDays == 1) "day" else "days"} left",
                                    )
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (completedCount == 30) {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    ThirtyDayMilestoneProgressBar(
                        completedCount = completedCount,
                        animatedFraction = animatedFraction,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        tertiaryColor = tertiaryColor,
                        trackColor = trackColor
                    )

                    Text(
                        text = motivationText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stat Tiles (Completed, Streak, Practice Time, Active Day)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardStatTile(
                    icon = Icons.Outlined.EmojiEvents,
                    label = tr("Abgeschlossen", "Ολοκληρώθηκαν", "Completed"),
                    value = "$completedCount / 30",
                    modifier = Modifier.weight(1f)
                )
                DashboardStatTile(
                    icon = Icons.Outlined.LocalFireDepartment,
                    label = tr("Serie", "Σερί", "Streak"),
                    value = lang.pick(
                        de = "$bestStreak ${if (bestStreak == 1) "Tag" else "Tage"}",
                        el = "$bestStreak ${if (bestStreak == 1) "ημέρα" else "ημέρες"}",
                        en = "$bestStreak ${if (bestStreak == 1) "day" else "days"}",
                    ),
                    modifier = Modifier.weight(1f)
                )
                DashboardStatTile(
                    icon = Icons.Outlined.AccessTime,
                    label = tr("Übungszeit", "Χρόνος", "Practice"),
                    value = lang.pick(
                        de = "${progress.totalPracticeMinutes} Min.",
                        el = "${progress.totalPracticeMinutes} λεπτά",
                        en = "${progress.totalPracticeMinutes} min",
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // Optional Direct Action Row (Start Current Day / Open Full Dashboard)
            if (onStartCurrentDay != null || onOpenFullDashboard != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Today,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = lang.pick(
                                de = "Nächster Schritt · Tag $currentDay: $currentDayTopic",
                                el = "Επόμενο βήμα · Ημέρα $currentDay: $currentDayTopic",
                                en = "Next step · Day $currentDay: $currentDayTopic",
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (onStartCurrentDay != null) {
                            Button(
                                onClick = onStartCurrentDay,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("dashboard_start_current_day_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (completedCount == 0) {
                                        lang.pick(
                                            de = "Tag $currentDay starten",
                                            el = "Έναρξη Ημέρας $currentDay",
                                            en = "Start Day $currentDay",
                                        )
                                    } else {
                                        lang.pick(
                                            de = "Tag $currentDay fortsetzen",
                                            el = "Συνέχεια Ημέρας $currentDay",
                                            en = "Continue Day $currentDay",
                                        )
                                    }
                                )
                            }
                        }
                        if (onOpenFullDashboard != null) {
                            OutlinedButton(
                                onClick = onOpenFullDashboard,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("dashboard_open_all_days_button")
                            ) {
                                Text(tr("Alle 30 Tage", "Όλες οι 30 ημέρες", "All 30 days"))
                            }
                        }
                    }
                }
            }

            // 4-Week Milestone Mini Bars
            if (showWeekMilestones) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr("Wochen-Meilensteine", "Εβδομαδιαία ορόσημα", "Weekly milestones"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        weekMilestones.forEach { milestone ->
                            val weekTotal = milestone.range.count()
                            val weekDone = milestone.range.count { it in completedSet }
                            val weekFraction = (weekDone.toFloat() / weekTotal).coerceIn(0f, 1f)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { weekFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = if (weekDone == weekTotal) {
                                        MaterialTheme.colorScheme.tertiary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                Text(
                                    text = "${milestone.localizedLabel(lang)} ($weekDone/$weekTotal)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Interactive 30-Day Matrix Grid (5 rows x 6 columns)
            if (showInteractiveGrid) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr("Deine 30 Tage im Überblick", "Οι 30 ημέρες σου με μια ματιά", "Your 30 days at a glance"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val rows = (1..30).chunked(6)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { weekRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                weekRow.forEach { day ->
                                    val isCompleted = day in completedSet
                                    val isCurrent = day == currentDay
                                    val stateLabel = when {
                                        isCompleted -> lang.pick(
                                            de = "Tag $day abgeschlossen",
                                            el = "Ημέρα $day ολοκληρώθηκε",
                                            en = "Day $day completed",
                                        )
                                        isCurrent -> lang.pick(
                                            de = "Tag $day aktuell empfohlen",
                                            el = "Ημέρα $day προτεινόμενη σήμερα",
                                            en = "Day $day currently recommended",
                                        )
                                        else -> lang.pick(
                                            de = "Tag $day offen",
                                            el = "Ημέρα $day διαθέσιμη",
                                            en = "Day $day open",
                                        )
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onDayClick(day) }
                                            .semantics { contentDescription = stateLabel }
                                            .testTag("dashboard_day_$day"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = when {
                                            isCompleted -> MaterialTheme.colorScheme.primary
                                            isCurrent -> MaterialTheme.colorScheme.tertiaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceContainer
                                        },
                                        border = when {
                                            isCurrent && !isCompleted -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary)
                                            !isCompleted -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            else -> null
                                        }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isCompleted) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = "$day",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = MaterialTheme.colorScheme.onPrimary
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = "$day",
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                                    ),
                                                    color = if (isCurrent) {
                                                        MaterialTheme.colorScheme.onTertiaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendItem(
                            color = MaterialTheme.colorScheme.primary,
                            label = tr("Abgeschlossen", "Ολοκληρώθηκε", "Completed")
                        )
                        LegendItem(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            borderColor = MaterialTheme.colorScheme.tertiary,
                            label = tr("Aktuell", "Τρέχουσα", "Current")
                        )
                        LegendItem(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            label = tr("Offen", "Ανοιχτή", "Open")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThirtyDayMilestoneProgressBar(
    completedCount: Int,
    animatedFraction: Float,
    primaryColor: androidx.compose.ui.graphics.Color,
    secondaryColor: androidx.compose.ui.graphics.Color,
    tertiaryColor: androidx.compose.ui.graphics.Color,
    trackColor: androidx.compose.ui.graphics.Color,
) {
    val lang = LocalAppLanguage.current
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val progressDesc = lang.pick(
        de = "Fortschrittsbalken: $completedCount von 30 Tagen abgeschlossen",
        el = "Μπάρα προόδου: $completedCount από 30 ημέρες ολοκληρώθηκαν",
        en = "Progress bar: $completedCount of 30 days completed",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = progressDesc
            }
            .testTag("dashboard_linear_progress"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
                .clip(CircleShape)
                .background(trackColor)
        ) {
            if (animatedFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction.coerceIn(0.03f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = if (completedCount == 30) {
                                    listOf(primaryColor, tertiaryColor)
                                } else {
                                    listOf(primaryColor, secondaryColor)
                                }
                            )
                        )
                )
            }
            // Subtle milestone tick lines at Day 10 (1/3) and Day 20 (2/3)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val tick1X = size.width * (10f / 30f)
                val tick2X = size.width * (20f / 30f)
                val strokeWidth = 1.5.dp.toPx()
                drawLine(
                    color = outlineColor.copy(alpha = 0.7f),
                    start = Offset(tick1X, 3.dp.toPx()),
                    end = Offset(tick1X, size.height - 3.dp.toPx()),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = outlineColor.copy(alpha = 0.7f),
                    start = Offset(tick2X, 3.dp.toPx()),
                    end = Offset(tick2X, size.height - 3.dp.toPx()),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }
        }

        // Milestone Labels Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MilestoneScaleLabel(label = tr("Tag 1", "Ημ. 1", "Day 1"), reached = completedCount >= 1)
            MilestoneScaleLabel(label = tr("Tag 10", "Ημ. 10", "Day 10"), reached = completedCount >= 10)
            MilestoneScaleLabel(label = tr("Tag 20", "Ημ. 20", "Day 20"), reached = completedCount >= 20)
            MilestoneScaleLabel(label = tr("Tag 30", "Ημ. 30", "Day 30"), reached = completedCount >= 30)
        }
    }
}

@Composable
private fun MilestoneScaleLabel(
    label: String,
    reached: Boolean,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (reached) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (reached) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

private fun computeLongestStreak(completedDays: Set<Int>): Int {
    if (completedDays.isEmpty()) return 0
    var best = 0
    var current = 0
    for (day in 1..30) {
        if (day in completedDays) {
            current += 1
            if (current > best) best = current
        } else {
            current = 0
        }
    }
    return best
}

@Composable
private fun DashboardStatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LegendItem(
    color: androidx.compose.ui.graphics.Color,
    label: String,
    borderColor: androidx.compose.ui.graphics.Color? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier.size(12.dp),
            shape = RoundedCornerShape(3.dp),
            color = color,
            border = borderColor?.let { BorderStroke(1.dp, it) }
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
