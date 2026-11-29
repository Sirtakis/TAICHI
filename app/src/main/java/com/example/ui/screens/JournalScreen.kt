package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.JournalEntry
import com.example.data.model.LocalAppLanguage
import com.example.data.model.PracticeMood
import com.example.data.model.TaiChiStyle
import com.example.data.model.UiState
import com.example.data.model.tr
import com.example.ui.components.JournalReflectionDialog
import com.example.ui.components.WeeklyMoodTrendCard
import com.example.ui.components.mindfulnessLabel
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun JournalScreen(
    journalEntriesState: UiState<List<JournalEntry>>,
    currentDay: Int,
    activeStyle: TaiChiStyle,
    onSaveEntry: (dayNumber: Int, lessonTitle: String, style: TaiChiStyle, mood: PracticeMood, mindfulnessLevel: Int, note: String) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    var selectedMoodFilter by remember { mutableStateOf<PracticeMood?>(null) }
    var showNewEntryDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = showNewEntryDialog) {
        showNewEntryDialog = false
    }

    val freeReflectionTitle = tr(
        de = "Freie Achtsamkeits-Reflexion",
        el = "Ελεύθερος στοχασμός ενσυνειδητότητας",
        en = "Open mindfulness reflection",
    )

    if (showNewEntryDialog) {
        JournalReflectionDialog(
            dayNumber = currentDay,
            lessonTitle = freeReflectionTitle,
            style = activeStyle,
            isPostPractice = false,
            onSave = { mood, level, note ->
                onSaveEntry(
                    currentDay,
                    freeReflectionTitle,
                    activeStyle,
                    mood,
                    level,
                    note
                )
                showNewEntryDialog = false
            },
            onDismiss = { showNewEntryDialog = false }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (journalEntriesState) {
            UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            is UiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Text(
                            text = journalEntriesState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                val allEntries = journalEntriesState.data
                val filteredEntries = remember(allEntries, selectedMoodFilter) {
                    val filter = selectedMoodFilter
                    if (filter == null) allEntries else allEntries.filter { it.mood == filter }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tr("Mein Tai-Chi-Tagebuch", "Το ημερολόγιο Τάι Τσι", "My Tai Chi Journal"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = tr(
                                    de = "Halte Stimmung, Achtsamkeit und ruhige Beobachtungen nach deinen Übungen fest.",
                                    el = "Κατέγραψε τη διάθεση, την ενσυνειδητότητα και ήρεμες παρατηρήσεις μετά τις ασκήσεις σου.",
                                    en = "Capture mood, mindfulness, and quiet reflections after your sessions.",
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    item {
                        JournalSummaryCard(
                            entries = allEntries,
                            onAddNewEntry = { showNewEntryDialog = true }
                        )
                    }

                    item {
                        WeeklyMoodTrendCard(
                            entries = allEntries,
                            onAddReflectionClick = { showNewEntryDialog = true }
                        )
                    }

                    if (allEntries.isNotEmpty()) {
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedMoodFilter == null,
                                        onClick = { selectedMoodFilter = null },
                                        label = {
                                            Text(
                                                lang.pick(
                                                    de = "Alle (${allEntries.size})",
                                                    el = "Όλα (${allEntries.size})",
                                                    en = "All (${allEntries.size})",
                                                )
                                            )
                                        },
                                        modifier = Modifier.testTag("journal_filter_all")
                                    )
                                }
                                items(PracticeMood.entries, key = { it.id }) { mood ->
                                    val count = allEntries.count { it.mood == mood }
                                    FilterChip(
                                        selected = selectedMoodFilter == mood,
                                        onClick = {
                                            selectedMoodFilter = if (selectedMoodFilter == mood) null else mood
                                        },
                                        label = { Text("${mood.localizedLabel(lang)} ($count)") },
                                        modifier = Modifier.testTag("journal_filter_${mood.id}")
                                    )
                                }
                            }
                        }
                    }

                    if (allEntries.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Spa,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                    Text(
                                        text = tr(
                                            de = "Noch keine Reflexion eingetragen",
                                            el = "Δεν υπάρχει ακόμη καταχώριση",
                                            en = "No reflections recorded yet",
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = tr(
                                            de = "Nach jeder Lektion kannst du hier festhalten, wie sich Atem, Haltung und Stimmung angefühlt haben – oder starte direkt mit deinem ersten Eintrag.",
                                            el = "Μετά από κάθε μάθημα μπορείς να σημειώνεις εδώ πώς ένιωσες την αναπνοή, τη στάση και τη διάθεσή σου — ή ξεκίνα τώρα με την πρώτη σου καταχώριση.",
                                            en = "After every lesson you can record how your breath, posture, and mood felt — or start right away with your first entry.",
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else if (filteredEntries.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = tr(
                                            de = "Keine Einträge für diese Stimmung",
                                            el = "Δεν υπάρχουν καταχωρίσεις για αυτή τη διάθεση",
                                            en = "No entries for this mood",
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = tr(
                                            de = "Wähle „Alle“, um wieder alle gespeicherten Reflexionen anzuzeigen.",
                                            el = "Επίλεξε «Όλα» για να εμφανιστούν ξανά όλοι οι αποθηκευμένοι στοχασμοί.",
                                            en = "Select “All” to view all saved reflections again.",
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredEntries, key = { it.id }) { entry ->
                            JournalEntryCard(
                                entry = entry,
                                onDelete = { onDeleteEntry(entry.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalSummaryCard(
    entries: List<JournalEntry>,
    onAddNewEntry: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    val avgMindfulness = remember(entries) {
        if (entries.isEmpty()) 0.0 else entries.map { it.mindfulnessLevel }.average()
    }
    val topMood = remember(entries) {
        entries.groupingBy { it.mood }.eachCount().maxByOrNull { it.value }?.key
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = tr("Achtsamkeits-Überblick", "Επισκόπηση ενσυνειδητότητας", "Mindfulness Overview"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (entries.isEmpty()) {
                                tr(
                                    de = "Deine Reise beginnt mit der ersten Beobachtung.",
                                    el = "Το ταξίδι σου ξεκινά με την πρώτη παρατήρηση.",
                                    en = "Your journey begins with the first reflection.",
                                )
                            } else {
                                lang.pick(
                                    de = "Häufigste Stimmung: ${topMood?.localizedLabel(lang) ?: "–"}",
                                    el = "Συχνότερη διάθεση: ${topMood?.localizedLabel(lang) ?: "–"}",
                                    en = "Most frequent mood: ${topMood?.localizedLabel(lang) ?: "–"}",
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = tr("Einträge", "Καταχωρίσεις", "Entries"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = entries.size.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = tr("Ø Achtsamkeit", "Μ.Ο. Ενσυνειδητότητας", "Avg. Mindfulness"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (entries.isEmpty()) {
                                "–"
                            } else {
                                String.format(lang.javaLocale(), "%.1f / 5", avgMindfulness)
                            },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Button(
                onClick = onAddNewEntry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("journal_new_entry_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr("Neuer Eintrag", "Νέα καταχώριση", "New entry"))
            }
        }
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntry,
    onDelete: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    val style = TaiChiStyle.fromString(entry.style)
    val dateLabel = remember(entry.createdAtMillis, lang) {
        val pattern = when (lang) {
            AppLanguage.GERMAN -> "dd. MMM yyyy · HH:mm"
            AppLanguage.GREEK -> "dd MMM yyyy · HH:mm"
            AppLanguage.ENGLISH -> "MMM dd, yyyy · HH:mm"
        }
        val formatted = SimpleDateFormat(pattern, lang.javaLocale()).format(Date(entry.createdAtMillis))
        if (lang == AppLanguage.GERMAN) "$formatted Uhr" else formatted
    }
    val headerLabel = when {
        entry.dayNumber in 1..30 -> lang.pick(
            de = "Tag ${entry.dayNumber}",
            el = "Ημέρα ${entry.dayNumber}",
            en = "Day ${entry.dayNumber}",
        )
        entry.dayNumber == 0 -> tr("5-Minuten-Übung", "Άσκηση 5 λεπτών", "5-Minute Practice")
        else -> tr("Freie Reflexion", "Ελεύθερος στοχασμός", "Open reflection")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journal_entry_${entry.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (entry.lessonTitle.isNotBlank()) {
                            "$headerLabel · ${entry.lessonTitle}"
                        } else {
                            headerLabel
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("journal_delete_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = tr("Eintrag löschen", "Διαγραφή καταχώρισης", "Delete entry"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SelfImprovement,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = entry.mood.localizedLabel(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = style.localizedName(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tr("Achtsamkeit:", "Ενσυνειδητότητα:", "Mindfulness:"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { dot ->
                        val active = dot <= entry.mindfulnessLevel
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }
                Text(
                    text = "${entry.mindfulnessLevel}/5 (${mindfulnessLabel(entry.mindfulnessLevel, lang)})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (entry.note.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
