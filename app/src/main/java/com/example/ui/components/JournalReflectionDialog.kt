package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppLanguage
import com.example.data.model.PracticeMood
import com.example.data.model.TaiChiStyle
import com.example.data.model.tr

private fun quickReflectionPromptsFor(language: AppLanguage): List<String> = when (language) {
    AppLanguage.GERMAN -> listOf(
        "Atem ruhiger",
        "Schultern lockerer",
        "Kopf klarer",
        "Mehr Erdung",
        "Sanfter Energiefluss",
    )
    AppLanguage.GREEK -> listOf(
        "Πιο ήρεμη αναπνοή",
        "Χαλαροί ώμοι",
        "Καθαρό μυαλό",
        "Περισσότερη γείωση",
        "Απαλή ροή ενέργειας",
    )
    AppLanguage.ENGLISH -> listOf(
        "Calmer breath",
        "Looser shoulders",
        "Clearer mind",
        "More grounded",
        "Gentle energy flow",
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalReflectionDialog(
    dayNumber: Int,
    lessonTitle: String,
    style: TaiChiStyle,
    isPostPractice: Boolean = true,
    onSave: (mood: PracticeMood, mindfulnessLevel: Int, note: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    var selectedMood by remember { mutableStateOf(PracticeMood.PEACEFUL) }
    var mindfulnessLevel by remember { mutableIntStateOf(4) }
    var noteText by remember { mutableStateOf("") }
    val quickReflectionPrompts = remember(lang) { quickReflectionPromptsFor(lang) }

    val contextLabel = when {
        dayNumber in 1..30 -> lang.pick(
            de = "Tag $dayNumber · ${style.localizedName(lang)}",
            el = "Ημέρα $dayNumber · ${style.localizedName(lang)}",
            en = "Day $dayNumber · ${style.localizedName(lang)}",
        )
        dayNumber == 0 -> lang.pick(
            de = "5-Minuten-Übung · ${style.localizedName(lang)}",
            el = "Άσκηση 5 λεπτών · ${style.localizedName(lang)}",
            en = "5-Minute Practice · ${style.localizedName(lang)}",
        )
        else -> lang.pick(
            de = "Achtsamkeits-Tagebuch · ${style.localizedName(lang)}",
            el = "Ημερολόγιο Ενσυνειδητότητας · ${style.localizedName(lang)}",
            en = "Mindfulness Journal · ${style.localizedName(lang)}",
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .testTag("journal_reflection_dialog"),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(
                            imageVector = if (isPostPractice) Icons.Outlined.Spa else Icons.Outlined.EditNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contextLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isPostPractice) {
                                tr(
                                    de = "Kurze Reflexion nach der Übung",
                                    el = "Σύντομος στοχασμός μετά την άσκηση",
                                    en = "Brief post-practice reflection",
                                )
                            } else {
                                tr(
                                    de = "Gedanken im Tagebuch festhalten",
                                    el = "Καταγραφή σκέψεων στο ημερολόγιο",
                                    en = "Record thoughts in your journal",
                                )
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (lessonTitle.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lessonTitle,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Mood Selection
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr("Wie ist deine Stimmung jetzt?", "Πώς είναι η διάθεσή σου τώρα;", "How is your mood right now?"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PracticeMood.entries.forEach { mood ->
                            val selected = mood == selectedMood
                            FilterChip(
                                selected = selected,
                                onClick = { selectedMood = mood },
                                label = { Text(mood.localizedLabel(lang)) },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("journal_mood_${mood.id}")
                            )
                        }
                    }
                    Text(
                        text = selectedMood.localizedDescription(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Mindfulness Scale (1..5)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Wie achtsam warst du?", "Πόσο συνειδητός ήσουν;", "How mindful did you feel?"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$mindfulnessLevel / 5 · ${mindfulnessLabel(mindfulnessLevel, lang)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..5).forEach { level ->
                            val selected = level == mindfulnessLevel
                            Surface(
                                onClick = { mindfulnessLevel = level },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("journal_mindfulness_$level")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text(
                                        text = level.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Thought Starters + Note Field
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(
                            de = "Kurze Gedanken & Körpergefühl (optional)",
                            el = "Σύντομες σκέψεις & αίσθηση σώματος (προαιρετικό)",
                            en = "Short thoughts & body feel (optional)",
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickReflectionPrompts.forEach { snippet ->
                            Surface(
                                onClick = {
                                    noteText = if (noteText.isBlank()) {
                                        snippet
                                    } else if (!noteText.contains(snippet, ignoreCase = true)) {
                                        "${noteText.trimEnd()} · $snippet"
                                    } else {
                                        noteText
                                    }
                                },
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SelfImprovement,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+ $snippet",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { if (it.length <= 600) noteText = it },
                        placeholder = {
                            Text(
                                tr(
                                    de = "Was nimmst du aus der Einheit mit? Wie fühlten sich Atem und Stand an?",
                                    el = "Τι κρατάς από τη σημερινή άσκηση; Πώς ένιωσες την αναπνοή και τη στάση σου;",
                                    en = "What are you taking from this session? How did your breath and stance feel?",
                                )
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_note_input")
                    )
                }

                // Actions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSave(selectedMood, mindfulnessLevel, noteText) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("journal_save_button")
                    ) {
                        Text(tr("Im Tagebuch speichern", "Αποθήκευση στο ημερολόγιο", "Save to journal"))
                    }

                    if (isPostPractice) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("journal_skip_button")
                        ) {
                            Text(tr("Später reflektieren", "Στοχασμός αργότερα", "Reflect later"))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("journal_skip_button")
                        ) {
                            Text(tr("Abbrechen", "Ακύρωση", "Cancel"))
                        }
                    }
                }
            }
        }
    }
}

fun mindfulnessLabel(level: Int, language: AppLanguage = AppLanguage.GERMAN): String = when (level.coerceIn(1, 5)) {
    1 -> language.pick("Sehr unruhig", "Πολύ ανήσυχος", "Very restless")
    2 -> language.pick("Etwas abgelenkt", "Λίγο αφηρημένος", "A bit distracted")
    3 -> language.pick("Ausgeglichen", "Ισορροπημένος", "Balanced")
    4 -> language.pick("Ruhig & präsent", "Ήρεμος & παρών", "Calm & present")
    else -> language.pick("Tief im Fluss", "Βαθιά στη ροή", "Deeply in flow")
}
