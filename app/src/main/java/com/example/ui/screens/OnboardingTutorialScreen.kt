package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppLanguage
import com.example.data.model.TaiChiStyle
import com.example.data.model.tr
import com.example.ui.components.CompactLanguageSelectorRow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos

@Composable
fun OnboardingTutorialScreen(
    initialStyle: TaiChiStyle,
    currentDay: Int,
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectStyle: (TaiChiStyle) -> Unit,
    onFinishToMenu: (TaiChiStyle) -> Unit,
    onFinishAndStartLesson: (TaiChiStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    var chosenStyle by remember(initialStyle) { mutableStateOf(initialStyle) }

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar: Step Counter + Skip Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = tr(
                            "Schritt ${pagerState.currentPage + 1} von 3",
                            "Βήμα ${pagerState.currentPage + 1} από 3",
                            "Step ${pagerState.currentPage + 1} of 3"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                TextButton(
                    onClick = { onFinishToMenu(chosenStyle) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("onboarding_skip_button")
                ) {
                    Text(tr("Überspringen", "Παράλειψη", "Skip"))
                }
            }

            // Instant Language Selector directly in Onboarding
            CompactLanguageSelectorRow(
                selectedLanguage = selectedLanguage,
                onSelectLanguage = onSelectLanguage,
                modifier = Modifier.padding(vertical = 6.dp)
            )

            // Interactive 3-Step HorizontalPager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> OnboardingStepStyleSelection(
                        selectedStyle = chosenStyle,
                        onSelectStyle = { style ->
                            chosenStyle = style
                            onSelectStyle(style)
                        }
                    )

                    1 -> OnboardingStepInteractivePractice()

                    else -> OnboardingStepProgressAndMaster()
                }
            }

            // Bottom Navigation & Step Indicator Dots
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        val active = index == pagerState.currentPage
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 28.dp else 8.dp,
                            label = "onboarding_dot_width"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }

                if (pagerState.currentPage < 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (pagerState.currentPage > 0) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("onboarding_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tr("Zurück", "Πίσω", "Back"))
                            }
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp)
                                .testTag("onboarding_next_button")
                        ) {
                            Text(tr("Weiter", "Επόμενο", "Next"))
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onFinishAndStartLesson(chosenStyle) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("onboarding_start_day1_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                tr(
                                    "Jetzt mit Tag $currentDay starten",
                                    "Ξεκίνα τώρα την Ημέρα $currentDay",
                                    "Start Day $currentDay now"
                                )
                            )
                        }

                        OutlinedButton(
                            onClick = { onFinishToMenu(chosenStyle) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("onboarding_finish_menu_button")
                        ) {
                            Text(
                                tr(
                                    "Zuerst das Hauptmenü entdecken",
                                    "Εξερεύνησε πρώτα το κύριο μενού",
                                    "Explore the main menu first"
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepStyleSelection(
    selectedStyle: TaiChiStyle,
    onSelectStyle: (TaiChiStyle) -> Unit,
) {
    val lang = LocalAppLanguage.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_sanctuary),
                    contentDescription = tr("Ruhiger Tai-Chi-Garten", "Ήρεμος κήπος Tai Chi", "Calm Tai Chi garden"),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_master_avatar),
                            contentDescription = tr("Tai-Chi-Meister", "Δάσκαλος Tai Chi", "Tai Chi Master"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column {
                        Text(
                            text = tr("Willkommen bei Tai Chi 30", "Καλώς ήρθες στο Tai Chi 30", "Welcome to Tai Chi 30"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = tr("Wähle deinen Übungsstil", "Επίλεξε το στυλ εξάσκησης", "Choose your practice style"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Text(
            text = tr(
                "In 30 ruhigen Tagen lernst du Schritt für Schritt sanfte Tai-Chi-Bewegungen – je 10 bis 15 Minuten am Tag, ganz ohne Druck. Tippe auf den Stil, mit dem du starten möchtest:",
                "Σε 30 ήρεμες ημέρες μαθαίνεις βήμα-βήμα απαλές κινήσεις Tai Chi – 10 έως 15 λεπτά την ημέρα, χωρίς πίεση. Επίλεξε το στυλ με το οποίο θέλεις να ξεκινήσεις:",
                "Over 30 calm days you will learn gentle Tai Chi movements step by step — 10 to 15 minutes a day with zero pressure. Tap the style you want to start with:"
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TaiChiStyle.entries.forEach { style ->
            val isSelected = style == selectedStyle
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onSelectStyle(style) }
                    .testTag("onboarding_style_${style.firestoreValue.lowercase()}"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    }
                ),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.SelfImprovement,
                        contentDescription = if (isSelected) tr("Ausgewählt", "Επιλεγμένο", "Selected") else null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = style.localizedName(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = style.localizedSubtitle(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = style.localizedDescription(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepInteractivePractice() {
    var isBreathingDemoRunning by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var completedOneBreath by remember { mutableStateOf(false) }
    val cycleDuration = 8.0f

    LaunchedEffect(isBreathingDemoRunning) {
        if (!isBreathingDemoRunning) return@LaunchedEffect
        var lastNanos = 0L
        while (isBreathingDemoRunning) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
                    elapsedSec += dt
                    if (elapsedSec >= cycleDuration) {
                        elapsedSec = 0f
                        completedOneBreath = true
                        isBreathingDemoRunning = false
                    }
                }
                lastNanos = frameNanos
            }
        }
    }

    val isInhale = elapsedSec < 4.0f
    val phaseFraction = if (isInhale) (elapsedSec / 4.0f) else ((elapsedSec - 4.0f) / 4.0f)
    val eased = (1f - cos(phaseFraction.coerceIn(0f, 1f) * PI.toFloat())) * 0.5f
    val orbScale = when {
        !isBreathingDemoRunning -> 0.56f
        isInhale -> 0.44f + 0.44f * eased
        else -> 0.88f - 0.44f * eased
    }

    val accentColor by animateColorAsState(
        targetValue = if (isInhale) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
        label = "onboarding_breath_accent"
    )
    val containerColor = MaterialTheme.colorScheme.primaryContainer
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = tr("Bewegung, Atem & Klang", "Κίνηση, Αναπνοή & Ήχος", "Movement, Breath & Sound"),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = tr(
                "Jede Lektion führt dich visuell durch die Bewegung und synchronisiert deinen Atem – begleitet von meditativer Hintergrundmusik.",
                "Κάθε μάθημα σε καθοδηγεί οπτικά στην κίνηση και συγχρονίζει την αναπνοή σου με χαλαρωτική μουσική.",
                "Each lesson visually guides your movement and synchronizes your breath, accompanied by calming meditative soundscapes."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(134.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 6.dp.toPx()
                        drawCircle(
                            color = trackColor,
                            radius = size.minDimension / 2f - strokePx,
                            style = Stroke(width = strokePx)
                        )
                        if (isBreathingDemoRunning) {
                            drawArc(
                                color = accentColor,
                                startAngle = -90f,
                                sweepAngle = 360f * (elapsedSec / cycleDuration),
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                        val innerR = (size.minDimension / 2f - strokePx * 2f) * orbScale
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    containerColor,
                                    accentColor.copy(alpha = 0.25f)
                                )
                            ),
                            radius = innerR,
                            center = center
                        )
                    }
                    Text(
                        text = when {
                            isBreathingDemoRunning && isInhale -> tr("Einatmen", "Εισπνοή", "Inhale")
                            isBreathingDemoRunning -> tr("Ausatmen", "Εκπνοή", "Exhale")
                            completedOneBreath -> tr("Geschafft", "Μπράβο", "Done")
                            else -> "4s · 4s"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor
                    )
                }

                Text(
                    text = when {
                        isBreathingDemoRunning && isInhale -> tr(
                            "Ruhig durch die Nase einatmen und weich aufrichten…",
                            "Εισέπνευσε ήρεμα από τη μύτη και ανύψωσε απαλά το σώμα…",
                            "Inhale softly through your nose and gently lengthen upward…"
                        )
                        isBreathingDemoRunning -> tr(
                            "Langsam ausatmen und die Schultern sinken lassen…",
                            "Εξέπνευσε αργά και άφησε τους ώμους να χαλαρώσουν…",
                            "Exhale slowly and let your shoulders melt downward…"
                        )
                        completedOneBreath -> tr(
                            "Wunderbar! Genau in diesem ruhigen Rhythmus begleitet dich der Atem-Timer.",
                            "Υπέροχα! Με αυτόν τον ήρεμο ρυθμό σε συνοδεύει το χρονόμετρο αναπνοής.",
                            "Wonderful! That is the exact calm rhythm your guided breath timer follows."
                        )
                        else -> tr(
                            "Probiere direkt einen geführten Tai-Chi-Atemzug aus:",
                            "Δοκίμασε τώρα μια καθοδηγούμενη αναπνοή Tai Chi:",
                            "Try one guided Tai Chi breath right now:"
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                FilledTonalButton(
                    onClick = {
                        elapsedSec = 0f
                        isBreathingDemoRunning = !isBreathingDemoRunning
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("onboarding_try_breath_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Air,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isBreathingDemoRunning) tr("Stoppen", "Διακοπή", "Stop")
                        else if (completedOneBreath) tr("Noch einmal atmen", "Ανάπνευσε ξανά", "Breathe again")
                        else tr("1 Atemzug ausprobieren", "Δοκίμασε 1 αναπνοή", "Try 1 guided breath")
                    )
                }
            }
        }

        OnboardingFeatureTile(
            icon = Icons.Outlined.SelfImprovement,
            title = tr("Animierte Übungen & Fokus-Ansicht", "Κινούμενες ασκήσεις & προβολή εστίασης", "Animated Exercises & Focus View"),
            description = tr(
                "Beobachte Haltung, Armfluss und Gewichtsverlagerung in deinem eigenen Tempo.",
                "Παρακολούθησε στάση, ροή χεριών και μεταφορά βάρους στον δικό σου ρυθμό.",
                "Follow posture, arm flow, and weight transfer smoothly at your chosen tempo."
            )
        )
        OnboardingFeatureTile(
            icon = Icons.Outlined.MusicNote,
            title = tr("Beruhigende Hintergrundmusik", "Χαλαρωτική μουσική υπόκρουση", "Calming Background Soundscapes"),
            description = tr(
                "Wähle Bambusgarten, Klangschale oder Bergbach mit sanfter Lautstärkeregelung.",
                "Επίλεξε Κήπο Μπαμπού, Θιβετιανό Μπολ ή Ορεινό Ρυάκι με απαλό έλεγχο έντασης.",
                "Choose Bamboo Garden, Singing Bowl, or Mountain Stream with smooth volume control."
            )
        )
    }
}

@Composable
private fun OnboardingStepProgressAndMaster() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
            text = tr("Dein Weg durch die 30 Tage", "Η διαδρομή σου στις 30 ημέρες", "Your 30-Day Journey"),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = tr(
                "Alles bleibt lokal auf deinem Gerät gespeichert – ohne Registrierung und bereit, wann immer du dir eine ruhige Pause schenken möchtest.",
                "Όλα αποθηκεύονται τοπικά στη συσκευή σου — χωρίς εγγραφή, έτοιμα όποτε θέλεις μια ήρεμη παύση.",
                "Everything stays stored locally on your device — no account required and ready whenever you want a peaceful pause."
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OnboardingFeatureTile(
            icon = Icons.Outlined.Dashboard,
            title = tr("30-Tage-Dashboard & Meilensteine", "Πίνακας 30 Ημερών & Ορόσημα", "30-Day Dashboard & Milestones"),
            description = tr(
                "Verfolge abgeschlossene Tage, deine Serie und deine gesamte Übungszeit auf einen Blick.",
                "Παρακολούθησε ολοκληρωμένες ημέρες, το σερί και τον συνολικό χρόνο εξάσκησης με μια ματιά.",
                "Track completed days, streaks, daily quotes, and total practice minutes at a glance."
            )
        )

        OnboardingFeatureTile(
            icon = Icons.Outlined.EditNote,
            title = tr("Achtsamkeits-Tagebuch & Wochen-Trend", "Ημερολόγιο & Εβδομαδιαία Τάση", "Mindfulness Journal & Weekly Trend"),
            description = tr(
                "Halte Stimmung und Gedanken nach jeder Einheit fest und entdecke deinen Stimmungstrend über die Woche.",
                "Κατάγραψε διάθεση και σκέψεις μετά από κάθε άσκηση και δες την εβδομαδιαία σου τάση.",
                "Capture your mood and reflections after practice and visualize your weekly mood chart."
            )
        )

        OnboardingFeatureTile(
            icon = Icons.AutoMirrored.Outlined.ShowChart,
            title = tr("Tägliche Affirmationen & Erinnerung", "Καθημερινές Φράσεις & Υπενθύμιση", "Daily Affirmations & Reminders"),
            description = tr(
                "Starte mit motivierenden Worten und lass dich zu deiner Wunschzeit sanft ans Üben erinnern.",
                "Ξεκίνα με λόγια έμπνευσης και λάβε μια απαλή καθημερινή ειδοποίηση την ώρα που επιλέγεις.",
                "Begin with uplifting words and receive a gentle daily push reminder at your preferred time."
            )
        )

        OnboardingFeatureTile(
            icon = Icons.Outlined.AutoAwesome,
            title = tr("Persönlicher KI-Tai-Chi-Meister", "Προσωπικός Δάσκαλος Tai Chi AI", "Personal AI Tai Chi Master"),
            description = tr(
                "Frage im Meister-Chat jederzeit nach langsameren Erklärungen, Haltungstipps oder Begriffen aus dem Glossar.",
                "Ρώτησε τον Δάσκαλο οποιαδήποτε στιγμή για πιο αργές εξηγήσεις, συμβουλές στάσης ή όρους του γλωσσαριού.",
                "Ask the Master anytime for slower breakdowns, posture guidance, or glossary explanations."
            )
        )
    }
}

@Composable
private fun OnboardingFeatureTile(
    icon: ImageVector,
    title: String,
    description: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
