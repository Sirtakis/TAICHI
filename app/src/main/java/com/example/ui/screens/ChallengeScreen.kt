package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DailyReminderSettings
import com.example.data.model.JournalEntry
import com.example.data.model.LocalAppLanguage
import com.example.data.model.TaiChiCatalog
import com.example.data.model.UserProgress
import com.example.data.model.tr
import com.example.ui.components.ChallengeProgressDashboard
import com.example.ui.components.DailyQuoteWidgetCard
import com.example.ui.components.DailyReminderCard
import com.example.ui.components.LanguageSwitcherCard
import com.example.ui.components.WeeklyMoodTrendCard

@Composable
fun ChallengeScreen(
    progress: UserProgress,
    journalEntries: List<JournalEntry>,
    reminderSettings: DailyReminderSettings,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectDay: (Int) -> Unit,
    onOpenJournal: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onSelectReminderTime: (Int, Int) -> Unit,
    onToggleSkipReminderIfPracticedToday: (Boolean) -> Unit,
    onSendTestReminder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val currentDay = progress.currentDay.toInt().coerceIn(1, 30)
    val activeStyle = progress.styleEnum()
    val completedSet = progress.completedDays.map { it.toInt() }.toSet()
    val topics = remember(lang) { TaiChiCatalog.dayFocusTopics(lang) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LanguageSwitcherCard(
                    selectedLanguage = selectedLanguage,
                    onSelectLanguage = onSelectLanguage,
                )
            }

            item {
                ChallengeProgressDashboard(
                    progress = progress,
                    onDayClick = onSelectDay,
                    showInteractiveGrid = true,
                    showWeekMilestones = true,
                    onStartCurrentDay = { onSelectDay(currentDay) },
                )
            }

            item {
                DailyQuoteWidgetCard()
            }

            item {
                WeeklyMoodTrendCard(
                    entries = journalEntries,
                    onAddReflectionClick = onOpenJournal
                )
            }

            item {
                DailyReminderCard(
                    settings = reminderSettings,
                    currentDay = currentDay,
                    activeStyle = activeStyle,
                    onToggleReminder = onToggleReminder,
                    onSelectReminderTime = onSelectReminderTime,
                    onToggleSkipIfPracticedToday = onToggleSkipReminderIfPracticedToday,
                    onSendTestReminder = onSendTestReminder,
                )
            }

            itemsIndexed(topics) { index, topic ->
                val day = index + 1
                val isCompleted = day in completedSet
                val isCurrent = day == currentDay

                val weekHeader = when (day) {
                    1 -> tr(
                        "Woche 1 · Wurzeln, Stand & Atmung",
                        "Εβδομάδα 1 · Ρίζες, Στάση & Αναπνοή",
                        "Week 1 · Roots, Stance & Breathing"
                    )
                    8 -> tr(
                        "Woche 2 · Gewichtsverlagerung & Fluss",
                        "Εβδομάδα 2 · Μεταφορά Βάρους & Ροή",
                        "Week 2 · Weight Shifting & Flow"
                    )
                    16 -> tr(
                        "Woche 3 · Mitte, Balance & Raum",
                        "Εβδομάδα 3 · Κέντρο, Ισορροπία & Χώρος",
                        "Week 3 · Center, Balance & Space"
                    )
                    24 -> tr(
                        "Woche 4 · Verfeinerung & Abschlussform",
                        "Εβδομάδα 4 · Εκλέπτυνση & Τελική Φόρμα",
                        "Week 4 · Refinement & Closing Form"
                    )
                    else -> null
                }

                if (weekHeader != null) {
                    Text(
                        text = weekHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                    )
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectDay(day) }
                        .testTag("challenge_day_$day"),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isCurrent -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            isCompleted -> MaterialTheme.colorScheme.surfaceContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                    ),
                    border = BorderStroke(
                        width = if (isCurrent) 2.dp else 1.dp,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                isCompleted -> MaterialTheme.colorScheme.primary
                                isCurrent -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$day",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = when {
                                        isCompleted -> MaterialTheme.colorScheme.onPrimary
                                        isCurrent -> MaterialTheme.colorScheme.onTertiary
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = tr("Tag $day", "Ημέρα $day", "Day $day"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (isCurrent) {
                                    Surface(
                                        shape = MaterialTheme.shapes.extraSmall,
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            text = tr("Heute empfohlen", "Προτείνεται σήμερα", "Recommended today"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Icon(
                            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = if (isCompleted) {
                                tr("Tag $day abgeschlossen", "Ημέρα $day ολοκληρωμένη", "Day $day completed")
                            } else {
                                tr("Tag $day öffnen", "Άνοιγμα Ημέρας $day", "Open Day $day")
                            },
                            tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
