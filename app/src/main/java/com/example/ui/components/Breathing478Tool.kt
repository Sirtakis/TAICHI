package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppLanguage
import com.example.data.model.tr
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val INHALE_MS = 4_000L
private const val HOLD_MS = 7_000L
private const val EXHALE_MS = 8_000L
private const val TOTAL_CYCLE_MS = INHALE_MS + HOLD_MS + EXHALE_MS // 19 seconds

enum class BreathingPhase(
    val shortLabel: String,
    val instruction: String,
    val durationSeconds: Int,
) {
    INHALE(
        shortLabel = "Einatmen",
        instruction = "Ruhig durch die Nase einatmen",
        durationSeconds = 4
    ),
    HOLD(
        shortLabel = "Halten",
        instruction = "Den Atem weich und ohne Druck halten",
        durationSeconds = 7
    ),
    EXHALE(
        shortLabel = "Ausatmen",
        instruction = "Langsam und gleichmäßig ausatmen",
        durationSeconds = 8
    );

    fun localizedShortLabel(language: AppLanguage): String = when (this) {
        INHALE -> language.pick("Einatmen", "Εισπνοή", "Inhale")
        HOLD -> language.pick("Halten", "Κράτημα", "Hold")
        EXHALE -> language.pick("Ausatmen", "Εκπνοή", "Exhale")
    }

    fun localizedInstruction(language: AppLanguage): String = when (this) {
        INHALE -> language.pick(
            de = "Ruhig durch die Nase einatmen",
            el = "Εισέπνευσε ήρεμα από τη μύτη",
            en = "Inhale calmly through your nose",
        )
        HOLD -> language.pick(
            de = "Den Atem weich und ohne Druck halten",
            el = "Κράτησε την αναπνοή απαλά, χωρίς πίεση",
            en = "Hold your breath softly without tension",
        )
        EXHALE -> language.pick(
            de = "Langsam und gleichmäßig ausatmen",
            el = "Εξέπνευσε αργά και ομοιόμορφα",
            en = "Exhale slowly and smoothly",
        )
    }
}

private data class CycleOption(val cycles: Int?) {
    fun localizedLabel(language: AppLanguage): String = if (cycles == null) {
        language.pick("Endlos", "Απεριόριστο", "Endless")
    } else {
        language.pick("$cycles Zyklen", "$cycles κύκλοι", "$cycles cycles")
    }
}

private val cycleOptions = listOf(
    CycleOption(3),
    CycleOption(4),
    CycleOption(6),
    CycleOption(null),
)

@Composable
fun Breathing478Card(
    onOpenFocusDialog: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("breathing_478_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Air,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Column {
                        Text(
                            text = tr("4-7-8 Atem-Tool", "Εργαλείο αναπνοής 4-7-8", "4-7-8 Breathing Tool"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tr(
                                de = "4s Einatmen · 7s Halten · 8s Ausatmen",
                                el = "4δ Εισπνοή · 7δ Κράτημα · 8δ Εκπνοή",
                                en = "4s Inhale · 7s Hold · 8s Exhale",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (onOpenFocusDialog != null) {
                    IconButton(
                        onClick = onOpenFocusDialog,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("breathing_expand_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OpenInFull,
                            contentDescription = tr("Atem-Tool vergrößern", "Μεγέθυνση εργαλείου αναπνοής", "Expand breathing tool"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Breathing478InteractiveCore(
                circleMaxSizeDp = 228,
                showCycleSelector = true
            )
        }
    }
}

@Composable
fun Breathing478FocusDialog(
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .testTag("breathing_478_focus_dialog"),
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
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("4-7-8 Atemführung", "Καθοδηγούμενη αναπνοή 4-7-8", "4-7-8 Breathing Guide"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tr(
                                de = "Folge dem ruhigen Kreis in deinem eigenen Tempo",
                                el = "Ακολούθησε τον ήρεμο κύκλο στον δικό σου ρυθμό",
                                en = "Follow the calm circle at your own pace",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("breathing_dialog_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = tr("Atem-Tool schließen", "Κλείσιμο εργαλείου αναπνοής", "Close breathing tool")
                        )
                    }
                }

                Breathing478InteractiveCore(
                    circleMaxSizeDp = 264,
                    showCycleSelector = true
                )
            }
        }
    }
}

@Composable
private fun Breathing478InteractiveCore(
    circleMaxSizeDp: Int,
    showCycleSelector: Boolean,
) {
    val lang = LocalAppLanguage.current
    val haptic = LocalHapticFeedback.current

    var isRunning by remember { mutableStateOf(false) }
    var elapsedInCycleMs by remember { mutableLongStateOf(0L) }
    var completedCycles by remember { mutableIntStateOf(0) }
    var targetCycles by remember { mutableStateOf<Int?>(4) }
    var hapticsEnabled by remember { mutableStateOf(true) }

    val isSessionCompleted = targetCycles != null &&
        completedCycles >= (targetCycles ?: 0) &&
        !isRunning

    val phase = when {
        elapsedInCycleMs < INHALE_MS -> BreathingPhase.INHALE
        elapsedInCycleMs < INHALE_MS + HOLD_MS -> BreathingPhase.HOLD
        else -> BreathingPhase.EXHALE
    }

    val phaseElapsedMs = when (phase) {
        BreathingPhase.INHALE -> elapsedInCycleMs
        BreathingPhase.HOLD -> elapsedInCycleMs - INHALE_MS
        BreathingPhase.EXHALE -> elapsedInCycleMs - INHALE_MS - HOLD_MS
    }

    val phaseDurationMs = when (phase) {
        BreathingPhase.INHALE -> INHALE_MS
        BreathingPhase.HOLD -> HOLD_MS
        BreathingPhase.EXHALE -> EXHALE_MS
    }

    val phaseProgress = (phaseElapsedMs.toFloat() / phaseDurationMs.toFloat()).coerceIn(0f, 1f)
    val remainingPhaseSeconds = ((phaseDurationMs - phaseElapsedMs + 999L) / 1000L)
        .toInt()
        .coerceIn(1, phase.durationSeconds)

    LaunchedEffect(isRunning, targetCycles) {
        if (!isRunning) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (isActive && isRunning) {
            val nowNanos = withFrameNanos { it }
            val deltaMs = ((nowNanos - lastNanos) / 1_000_000L).coerceIn(0L, 100L)
            lastNanos = nowNanos
            val nextElapsed = elapsedInCycleMs + deltaMs
            if (nextElapsed >= TOTAL_CYCLE_MS) {
                val nextCompleted = completedCycles + 1
                val target = targetCycles
                if (target != null && nextCompleted >= target) {
                    completedCycles = target
                    elapsedInCycleMs = 0L
                    isRunning = false
                } else {
                    completedCycles = nextCompleted
                    elapsedInCycleMs = nextElapsed % TOTAL_CYCLE_MS
                }
            } else {
                elapsedInCycleMs = nextElapsed
            }
        }
    }

    LaunchedEffect(phase, isRunning) {
        if (isRunning && hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val minCircleFraction = 0.38f
    val maxCircleFraction = 1.0f
    val animatedCircleFraction = when {
        !isRunning && elapsedInCycleMs == 0L -> 0.50f
        phase == BreathingPhase.INHALE -> {
            val eased = 0.5f - 0.5f * cos(phaseProgress * PI.toFloat())
            minCircleFraction + (maxCircleFraction - minCircleFraction) * eased
        }
        phase == BreathingPhase.HOLD -> {
            val subtlePulse = sin(phaseProgress * 4f * PI.toFloat()) * 0.02f
            0.98f + subtlePulse
        }
        else -> {
            val eased = 0.5f - 0.5f * cos(phaseProgress * PI.toFloat())
            maxCircleFraction - (maxCircleFraction - minCircleFraction) * eased
        }
    }

    val targetPhaseColor = when {
        isSessionCompleted -> MaterialTheme.colorScheme.primary
        !isRunning && elapsedInCycleMs == 0L -> MaterialTheme.colorScheme.primary
        phase == BreathingPhase.INHALE -> MaterialTheme.colorScheme.primary
        phase == BreathingPhase.HOLD -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }
    val phaseColor by animateColorAsState(
        targetValue = targetPhaseColor,
        animationSpec = tween(durationMillis = 350),
        label = "breathing_phase_color"
    )

    val phaseContainerColor = when {
        !isRunning && elapsedInCycleMs == 0L -> MaterialTheme.colorScheme.primaryContainer
        phase == BreathingPhase.INHALE -> MaterialTheme.colorScheme.primaryContainer
        phase == BreathingPhase.HOLD -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val animatedContainerColor by animateColorAsState(
        targetValue = phaseContainerColor,
        animationSpec = tween(durationMillis = 350),
        label = "breathing_container_color"
    )

    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val surfaceCenterColor = MaterialTheme.colorScheme.surfaceContainerLowest

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Phase step pills (4s / 7s / 8s)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BreathingPhase.entries.forEach { step ->
                val active = (isRunning || elapsedInCycleMs > 0L) && phase == step
                val stepColor = when (step) {
                    BreathingPhase.INHALE -> MaterialTheme.colorScheme.primary
                    BreathingPhase.HOLD -> MaterialTheme.colorScheme.tertiary
                    BreathingPhase.EXHALE -> MaterialTheme.colorScheme.secondary
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.small,
                    color = if (active) {
                        stepColor.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) stepColor else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${step.durationSeconds} s",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) stepColor else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = step.localizedShortLabel(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) stepColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Visual expanding & contracting breathing circle
        Box(
            modifier = Modifier
                .size(circleMaxSizeDp.dp)
                .aspectRatio(1f)
                .testTag("breathing_visual_circle"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val diameter = size.minDimension
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerRadius = diameter * 0.46f
                val strokeWidth = 5.dp.toPx()

                // Outer track circle
                drawCircle(
                    color = trackColor,
                    radius = outerRadius,
                    center = center,
                    style = Stroke(width = strokeWidth)
                )

                // Phase countdown progress arc
                if (isRunning || elapsedInCycleMs > 0L) {
                    drawArc(
                        color = phaseColor,
                        startAngle = -90f,
                        sweepAngle = 360f * phaseProgress,
                        useCenter = false,
                        topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                        size = Size(outerRadius * 2f, outerRadius * 2f),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Soft outer aura expanding & contracting
                val breathRadius = outerRadius * 0.90f * animatedCircleFraction
                drawCircle(
                    color = animatedContainerColor.copy(alpha = 0.48f),
                    radius = (breathRadius * 1.12f).coerceAtMost(outerRadius * 0.95f),
                    center = center
                )

                // Primary rhythmic breath circle
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            phaseColor.copy(alpha = 0.34f),
                            animatedContainerColor.copy(alpha = 0.88f)
                        ),
                        center = center,
                        radius = breathRadius.coerceAtLeast(1f)
                    ),
                    radius = breathRadius,
                    center = center
                )

                // Crisp inner ring around the rhythmic breath circle
                drawCircle(
                    color = phaseColor.copy(alpha = 0.85f),
                    radius = breathRadius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Calm core backdrop so text remains legible across all contraction sizes
                drawCircle(
                    color = surfaceCenterColor.copy(alpha = 0.86f),
                    radius = outerRadius * 0.34f,
                    center = center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                val centerMainText = when {
                    isSessionCompleted -> tr("Fertig", "Τέλος", "Done")
                    !isRunning && elapsedInCycleMs == 0L -> "4 · 7 · 8"
                    else -> "$remainingPhaseSeconds"
                }
                val centerSubText = when {
                    isSessionCompleted -> tr("Ruhig geatmet", "Ήρεμη αναπνοή", "Calmly breathed")
                    !isRunning && elapsedInCycleMs == 0L -> tr("Bereit", "Έτοιμο", "Ready")
                    else -> phase.localizedShortLabel(lang).uppercase(lang.javaLocale())
                }
                Text(
                    text = centerMainText,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = centerSubText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = phaseColor,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Dynamic guidance & cycle count
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = when {
                    isSessionCompleted -> tr(
                        de = "Wunderbar – du hast alle Zyklen ruhig abgeschlossen.",
                        el = "Υπέροχα — ολοκλήρωσες ήρεμα όλους τους κύκλους.",
                        en = "Wonderful — you calmly completed all cycles.",
                    )
                    !isRunning && elapsedInCycleMs == 0L -> tr(
                        de = "Setze oder stelle dich bequem hin und starte deinen Atemfluss.",
                        el = "Κάθισε ή στάσου άνετα και ξεκίνησε τη ροή της αναπνοής σου.",
                        en = "Sit or stand comfortably and begin your breathing flow.",
                    )
                    else -> phase.localizedInstruction(lang)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            val cycleLabel = if (targetCycles != null) {
                val displayCycle = if (isSessionCompleted) targetCycles else (completedCycles + 1).coerceAtMost(targetCycles!!)
                lang.pick(
                    de = "Zyklus $displayCycle von $targetCycles",
                    el = "Κύκλος $displayCycle από $targetCycles",
                    en = "Cycle $displayCycle of $targetCycles",
                )
            } else {
                lang.pick(
                    de = "Abgeschlossene Zyklen: $completedCycles",
                    el = "Ολοκληρωμένοι κύκλοι: $completedCycles",
                    en = "Completed cycles: $completedCycles",
                )
            }
            Text(
                text = cycleLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Primary Start/Pause & Reset controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (isSessionCompleted) {
                        completedCycles = 0
                        elapsedInCycleMs = 0L
                        isRunning = true
                    } else {
                        isRunning = !isRunning
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("breathing_toggle_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isRunning) {
                        tr("Atemführung pausieren", "Παύση αναπνοής", "Pause breathing guide")
                    } else {
                        tr("Atemführung starten", "Έναρξη αναπνοής", "Start breathing guide")
                    },
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isRunning -> tr("Pause", "Παύση", "Pause")
                        isSessionCompleted -> tr("Erneut starten", "Ξεκίνημα ξανά", "Restart")
                        elapsedInCycleMs > 0L -> tr("Fortsetzen", "Συνέχεια", "Resume")
                        else -> tr("Atemübung starten", "Έναρξη αναπνοής", "Start breathing")
                    }
                )
            }

            AnimatedVisibility(visible = elapsedInCycleMs > 0L || completedCycles > 0) {
                OutlinedButton(
                    onClick = {
                        isRunning = false
                        elapsedInCycleMs = 0L
                        completedCycles = 0
                    },
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("breathing_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = tr("Atemzähler zurücksetzen", "Επαναφορά μετρητή", "Reset breath counter"),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Cycle count & Haptic toggle
        if (showCycleSelector) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(cycleOptions, key = { it.cycles ?: -1 }) { option ->
                    val selected = targetCycles == option.cycles
                    FilterChip(
                        selected = selected,
                        onClick = {
                            targetCycles = option.cycles
                            if (option.cycles != null && completedCycles >= option.cycles && !isRunning) {
                                completedCycles = 0
                                elapsedInCycleMs = 0L
                            }
                        },
                        label = { Text(option.localizedLabel(lang)) },
                        modifier = Modifier.testTag("breathing_cycles_${option.cycles ?: "endless"}")
                    )
                }

                item {
                    FilterChip(
                        selected = hapticsEnabled,
                        onClick = { hapticsEnabled = !hapticsEnabled },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Vibration,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(tr("Haptik", "Δόνηση", "Haptics")) },
                        modifier = Modifier.testTag("breathing_haptics_chip")
                    )
                }
            }
        }
    }
}
