package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppLanguage
import com.example.data.model.tr
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

enum class ExerciseBreathCadence(
    val id: String,
    val label: String,
    val inhaleSec: Float,
    val exhaleSec: Float,
    val description: String,
) {
    MOVEMENT_SYNC(
        id = "movement_sync",
        label = "Form-Takt",
        inhaleSec = 4.5f,
        exhaleSec = 4.5f,
        description = "Synchron zum Rhythmus der aktuellen Übung"
    ),
    TAI_CHI_FLOW(
        id = "flow_4_4",
        label = "Fluss 4–4",
        inhaleSec = 4.0f,
        exhaleSec = 4.0f,
        description = "Gleichmäßiger 4-Sekunden-Atem für sanfte Formen"
    ),
    DEEP_ROOTING(
        id = "deep_5_5",
        label = "Tief 5–5",
        inhaleSec = 5.0f,
        exhaleSec = 5.0f,
        description = "Ruhiger, tiefer Bauchatem für Erdung & Qigong"
    ),
    GENTLE_RELEASE(
        id = "release_4_6",
        label = "Lösen 4–6",
        inhaleSec = 4.0f,
        exhaleSec = 6.0f,
        description = "Längeres Ausatmen zum Lösen von Anspannung"
    );

    fun localizedLabel(language: AppLanguage): String = when (this) {
        MOVEMENT_SYNC -> language.pick("Form-Takt", "Ρυθμός φόρμας", "Form Sync")
        TAI_CHI_FLOW -> language.pick("Fluss 4–4", "Ροή 4–4", "Flow 4–4")
        DEEP_ROOTING -> language.pick("Tief 5–5", "Βαθύ 5–5", "Deep 5–5")
        GENTLE_RELEASE -> language.pick("Lösen 4–6", "Χαλάρωση 4–6", "Release 4–6")
    }

    fun localizedDescription(language: AppLanguage): String = when (this) {
        MOVEMENT_SYNC -> language.pick(
            de = "Synchron zum Rhythmus der aktuellen Übung",
            el = "Συγχρονισμένο με τον ρυθμό της τρέχουσας άσκησης",
            en = "Synchronized with the rhythm of the current exercise",
        )
        TAI_CHI_FLOW -> language.pick(
            de = "Gleichmäßiger 4-Sekunden-Atem für sanfte Formen",
            el = "Ομοιόμορφη αναπνοή 4 δευτ. για απαλές φόρμες",
            en = "Even 4-second breath for gentle flowing forms",
        )
        DEEP_ROOTING -> language.pick(
            de = "Ruhiger, tiefer Bauchatem für Erdung & Qigong",
            el = "Ήρεμη, βαθιά κοιλιακή αναπνοή για γείωση & Τσιγκόνγκ",
            en = "Calm, deep belly breath for grounding & Qigong",
        )
        GENTLE_RELEASE -> language.pick(
            de = "Längeres Ausatmen zum Lösen von Anspannung",
            el = "Μεγαλύτερη εκπνοή για απελευθέρωση έντασης",
            en = "Longer exhale to release tension",
        )
    }
}

private enum class SessionBreathPhase {
    INHALE,
    EXHALE,
}

@Composable
fun GuidedExerciseBreathTimerCard(
    totalSessionSeconds: Int,
    movement: TaiChiMovementAnimation,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val haptic = LocalHapticFeedback.current
    var selectedCadence by remember(movement) { mutableStateOf(ExerciseBreathCadence.MOVEMENT_SYNC) }
    var isRunning by remember { mutableStateOf(false) }
    var hapticsEnabled by remember { mutableStateOf(true) }
    var elapsedSessionSec by remember(totalSessionSeconds) { mutableFloatStateOf(0f) }
    var breathCycleElapsedSec by remember(movement, selectedCadence) { mutableFloatStateOf(0f) }
    var completedBreaths by remember(totalSessionSeconds) { mutableIntStateOf(0) }
    var lastHapticPhase by remember { mutableStateOf<SessionBreathPhase?>(null) }

    val inhaleDuration = if (selectedCadence == ExerciseBreathCadence.MOVEMENT_SYNC) {
        (movement.cycleSeconds * 0.5f).coerceIn(3.5f, 6.0f)
    } else {
        selectedCadence.inhaleSec
    }
    val exhaleDuration = if (selectedCadence == ExerciseBreathCadence.MOVEMENT_SYNC) {
        (movement.cycleSeconds * 0.5f).coerceIn(3.5f, 6.0f)
    } else {
        selectedCadence.exhaleSec
    }
    val fullBreathCycleSec = inhaleDuration + exhaleDuration

    LaunchedEffect(isRunning, inhaleDuration, exhaleDuration, totalSessionSeconds) {
        if (!isRunning) return@LaunchedEffect
        var lastNanos = 0L
        while (isRunning && elapsedSessionSec < totalSessionSeconds) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.12f)
                    elapsedSessionSec = (elapsedSessionSec + deltaSec).coerceAtMost(totalSessionSeconds.toFloat())

                    val nextBreathPos = breathCycleElapsedSec + deltaSec
                    if (nextBreathPos >= fullBreathCycleSec) {
                        breathCycleElapsedSec = nextBreathPos % fullBreathCycleSec
                        completedBreaths += 1
                    } else {
                        breathCycleElapsedSec = nextBreathPos
                    }

                    if (elapsedSessionSec >= totalSessionSeconds.toFloat()) {
                        isRunning = false
                    }
                }
                lastNanos = frameNanos
            }
        }
    }

    val currentBreathPhase = if (breathCycleElapsedSec < inhaleDuration) {
        SessionBreathPhase.INHALE
    } else {
        SessionBreathPhase.EXHALE
    }

    LaunchedEffect(isRunning, currentBreathPhase, hapticsEnabled) {
        if (isRunning && hapticsEnabled && lastHapticPhase != currentBreathPhase) {
            if (lastHapticPhase != null) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            lastHapticPhase = currentBreathPhase
        } else if (!isRunning) {
            lastHapticPhase = null
        }
    }

    val phaseProgress = if (currentBreathPhase == SessionBreathPhase.INHALE) {
        (breathCycleElapsedSec / inhaleDuration).coerceIn(0f, 1f)
    } else {
        ((breathCycleElapsedSec - inhaleDuration) / exhaleDuration).coerceIn(0f, 1f)
    }

    // Smooth sinusoidal expansion (0..1) for calm organic orb feel
    val orbScale = if (currentBreathPhase == SessionBreathPhase.INHALE) {
        val eased = (1f - cos(phaseProgress * PI.toFloat())) * 0.5f
        0.44f + 0.44f * eased
    } else {
        val eased = (1f - cos(phaseProgress * PI.toFloat())) * 0.5f
        0.88f - 0.44f * eased
    }

    val phaseRemainingSec = if (currentBreathPhase == SessionBreathPhase.INHALE) {
        ceil((inhaleDuration - breathCycleElapsedSec).coerceAtLeast(0.1f)).toInt()
    } else {
        ceil((exhaleDuration - (breathCycleElapsedSec - inhaleDuration)).coerceAtLeast(0.1f)).toInt()
    }

    val remainingSessionSec = (totalSessionSeconds - elapsedSessionSec.toInt()).coerceAtLeast(0)
    val sessionMinutes = remainingSessionSec / 60
    val sessionSeconds = remainingSessionSec % 60
    val sessionTimeLabel = "%02d:%02d".format(sessionMinutes, sessionSeconds)
    val sessionFraction = (elapsedSessionSec / totalSessionSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)

    // Determine current exercise section (Aufwärmen / Hauptübung / Abschluss)
    val isDailyLesson = totalSessionSeconds >= 600
    val warmupEnd = if (isDailyLesson) 120f else 60f
    val mainEnd = if (isDailyLesson) 600f else 240f
    val activeStageIndex = when {
        elapsedSessionSec < warmupEnd -> 0
        elapsedSessionSec < mainEnd -> 1
        else -> 2
    }
    val activeStageLabel = when (activeStageIndex) {
        0 -> tr("Phase 1 · Aufwärmen", "Φάση 1 · Προθέρμανση", "Phase 1 · Warm-up")
        1 -> tr("Phase 2 · Hauptübung", "Φάση 2 · Κύρια άσκηση", "Phase 2 · Main practice")
        else -> tr("Phase 3 · Abschluss & Stille", "Φάση 3 · Κλείσιμο & Σιωπή", "Phase 3 · Closing & stillness")
    }

    val phaseTint by animateColorAsState(
        targetValue = if (currentBreathPhase == SessionBreathPhase.INHALE) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.tertiary
        },
        label = "guided_breath_phase_tint"
    )
    val phaseContainer by animateColorAsState(
        targetValue = if (currentBreathPhase == SessionBreathPhase.INHALE) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.tertiaryContainer
        },
        label = "guided_breath_phase_container"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    val cadenceTimeHint = String.format(
        lang.javaLocale(),
        lang.pick(
            de = "%.1f s Ein · %.1f s Aus",
            el = "%.1f δ Εισπνοή · %.1f δ Εκπνοή",
            en = "%.1fs In · %.1fs Out",
        ),
        inhaleDuration,
        exhaleDuration
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("guided_exercise_breath_timer_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, phaseTint.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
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
                        color = phaseContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Air,
                            contentDescription = null,
                            tint = phaseTint,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Column {
                        Text(
                            text = tr("Geführter Atem-Timer", "Καθοδηγούμενος χρονομετρητής αναπνοής", "Guided Breath Timer"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (selectedCadence == ExerciseBreathCadence.MOVEMENT_SYNC) {
                                lang.pick(
                                    de = "Synchron zu „${movement.localizedTitle(lang)}“ · $cadenceTimeHint",
                                    el = "Συγχρονισμένο με «${movement.localizedTitle(lang)}» · $cadenceTimeHint",
                                    en = "Synced to “${movement.localizedTitle(lang)}” · $cadenceTimeHint",
                                )
                            } else {
                                "${selectedCadence.localizedDescription(lang)} · $cadenceTimeHint"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = { hapticsEnabled = !hapticsEnabled },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("guided_breath_haptics_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Vibration,
                        contentDescription = if (hapticsEnabled) {
                            tr("Sanfte Atem-Haptik deaktivieren", "Απενεργοποίηση δόνησης αναπνοής", "Disable gentle breath haptics")
                        } else {
                            tr("Sanfte Atem-Haptik aktivieren", "Ενεργοποίηση δόνησης αναπνοής", "Enable gentle breath haptics")
                        },
                        tint = if (hapticsEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        }
                    )
                }
            }

            // Cadence Selector Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(ExerciseBreathCadence.entries, key = { it.id }) { cadence ->
                    FilterChip(
                        selected = cadence == selectedCadence,
                        onClick = {
                            selectedCadence = cadence
                            breathCycleElapsedSec = 0f
                        },
                        label = { Text(cadence.localizedLabel(lang)) },
                        modifier = Modifier.testTag("breath_cadence_${cadence.id}")
                    )
                }
            }

            val orbDescription = if (currentBreathPhase == SessionBreathPhase.INHALE) {
                lang.pick(
                    de = "Einatmen, noch $phaseRemainingSec Sekunden",
                    el = "Εισπνοή, απομένουν $phaseRemainingSec δευτερόλεπτα",
                    en = "Inhale, $phaseRemainingSec seconds left",
                )
            } else {
                lang.pick(
                    de = "Ausatmen, noch $phaseRemainingSec Sekunden",
                    el = "Εκπνοή, απομένουν $phaseRemainingSec δευτερόλεπτα",
                    en = "Exhale, $phaseRemainingSec seconds left",
                )
            }

            // Main Synchronized Breath Orb & Live Movement Cue Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .semantics {
                            contentDescription = orbDescription
                        }
                        .testTag("guided_breath_orb"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 6.dp.toPx()
                        val pad = strokePx / 2f + 2.dp.toPx()
                        val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                        val maxR = size.minDimension / 2f - strokePx

                        // Outer progress ring track
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        // Active breath phase sweep arc
                        drawArc(
                            color = phaseTint,
                            startAngle = -90f,
                            sweepAngle = 360f * phaseProgress,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        // Inner breathing aura circle
                        val innerRadius = maxR * (if (isRunning) orbScale else 0.62f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    phaseContainer.copy(alpha = 0.92f),
                                    phaseTint.copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = innerRadius * 1.15f
                            ),
                            radius = innerRadius,
                            center = center
                        )

                        // Luminous tip dot on arc
                        val angleRad = ((-90f + 360f * phaseProgress) * PI / 180.0)
                        val arcRadius = arcSize.width / 2f
                        val dotOffset = Offset(
                            x = center.x + (arcRadius * cos(angleRad)).toFloat(),
                            y = center.y + (arcRadius * sin(angleRad)).toFloat()
                        )
                        drawCircle(
                            color = phaseTint,
                            radius = 5.dp.toPx(),
                            center = dotOffset
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (currentBreathPhase == SessionBreathPhase.INHALE) {
                                tr("Einatmen", "Εισπνοή", "Inhale")
                            } else {
                                tr("Ausatmen", "Εκπνοή", "Exhale")
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = phaseTint
                        )
                        Text(
                            text = if (isRunning) "${phaseRemainingSec}s" else sessionTimeLabel,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = lang.pick(
                                de = "Zug #${completedBreaths + 1}",
                                el = "Αναπνοή #${completedBreaths + 1}",
                                en = "Breath #${completedBreaths + 1}",
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = phaseContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SelfImprovement,
                                contentDescription = null,
                                tint = phaseTint,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = activeStageLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Text(
                        text = if (currentBreathPhase == SessionBreathPhase.INHALE) {
                            movement.localizedInhaleCue(lang)
                        } else {
                            movement.localizedExhaleCue(lang)
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = lang.pick(
                                de = "Restzeit: $sessionTimeLabel",
                                el = "Υπόλοιπο: $sessionTimeLabel",
                                en = "Remaining: $sessionTimeLabel",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = lang.pick(
                                de = "$completedBreaths Züge",
                                el = "$completedBreaths αναπνοές",
                                en = "$completedBreaths breaths",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 3-Stage Lesson Progress Strip (Warm-up · Main · Closing)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(trackColor)
                ) {
                    if (sessionFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(sessionFraction.coerceIn(0.02f, 1f))
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(phaseTint)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StageChipLabel(tr("1. Aufwärmen", "1. Προθέρμανση", "1. Warm-up"), active = activeStageIndex == 0)
                    StageChipLabel(tr("2. Hauptübung", "2. Κύρια άσκηση", "2. Main"), active = activeStageIndex == 1)
                    StageChipLabel(tr("3. Abschluss", "3. Κλείσιμο", "3. Closing"), active = activeStageIndex == 2)
                }
            }

            // Start / Pause & Reset Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (remainingSessionSec == 0) {
                            elapsedSessionSec = 0f
                            breathCycleElapsedSec = 0f
                            completedBreaths = 0
                        }
                        isRunning = !isRunning
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("guided_breath_timer_toggle")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isRunning) {
                            tr("Atem-Timer pausieren", "Παύση χρονομετρητή", "Pause breath timer")
                        } else {
                            tr("Atem-Timer starten", "Έναρξη χρονομετρητή", "Start breath timer")
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isRunning -> tr("Atem-Timer pausieren", "Παύση χρονομετρητή", "Pause breath timer")
                            elapsedSessionSec > 0f && remainingSessionSec > 0 -> tr("Weiteratmen", "Συνέχεια αναπνοής", "Resume breathing")
                            else -> tr("Geführten Atem-Timer starten", "Έναρξη χρονομετρητή αναπνοής", "Start guided breath timer")
                        }
                    )
                }

                IconButton(
                    onClick = {
                        isRunning = false
                        elapsedSessionSec = 0f
                        breathCycleElapsedSec = 0f
                        completedBreaths = 0
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("guided_breath_timer_reset")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Replay,
                        contentDescription = tr("Atem-Timer zurücksetzen", "Επαναφορά χρονομετρητή", "Reset breath timer"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StageChipLabel(
    label: String,
    active: Boolean,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
        ),
        color = if (active) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    )
}
