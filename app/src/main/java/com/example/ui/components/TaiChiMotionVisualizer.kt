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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Speed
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
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.LocalAppLanguage
import com.example.data.model.tr
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class TaiChiMovementAnimation(
    val id: String,
    val title: String,
    val chineseSubtitle: String,
    val cycleSeconds: Float,
    val inhaleCue: String,
    val exhaleCue: String,
    val postureTip: String,
) {
    WUJI_BREATH(
        id = "wuji_breath",
        title = "Wuji-Stand & Qi sammeln",
        chineseSubtitle = "无极桩 · Verwurzeln & Bauchatmung",
        cycleSeconds = 8.0f,
        inhaleCue = "Hände sanft vor das Dantian heben",
        exhaleCue = "Schultern lösen & weich in die Knie sinken",
        postureTip = "Knie bleiben weich, Scheitel schwebt leicht nach oben."
    ),
    OPENING_FORM(
        id = "opening_form",
        title = "Das Öffnen (Himmel & Erde)",
        chineseSubtitle = "起势 · Sanftes Aufsteigen & Sinken",
        cycleSeconds = 9.0f,
        inhaleCue = "Arme mühelos bis auf Schulterhöhe schweben lassen",
        exhaleCue = "Ellbogen zuerst sinken lassen, Handflächen sanft nach unten",
        postureTip = "Handgelenke bleiben locker wie von Wasser getragen."
    ),
    HOLD_THE_BALL(
        id = "hold_the_ball",
        title = "Ball halten & Mähne teilen",
        chineseSubtitle = "野马分鬃 · Energie sammeln & teilen",
        cycleSeconds = 10.0f,
        inhaleCue = "Gewicht sammeln & den Qi-Ball vor der Mitte formen",
        exhaleCue = "Weich nach außen gleiten – eine Hand hebt, eine erdet",
        postureTip = "Die Drehung entspringt aus der Taille, nicht aus den Schultern."
    ),
    WHITE_CRANE(
        id = "white_crane",
        title = "Der weiße Kranich",
        chineseSubtitle = "白鹤亮翅 · Flügel ausbreiten & Balance",
        cycleSeconds = 9.5f,
        inhaleCue = "Gewicht zurücknehmen & Arme vor dem Herzen sammeln",
        exhaleCue = "Oberen Flügel anheben, untere Hand ruhig neben der Hüfte",
        postureTip = "Vorderer Fuß ruht federleicht auf dem Fußballen."
    ),
    BRUSH_KNEE_PUSH(
        id = "brush_knee_push",
        title = "Knie streifen & schieben",
        chineseSubtitle = "搂膝拗步 · Bogenstand & fließender Druck",
        cycleSeconds = 10.0f,
        inhaleCue = "Gewicht nach hinten nehmen & Hand am Ohr vorbereiten",
        exhaleCue = "Nach vorn fließen – unten streifen, oben ruhig schieben",
        postureTip = "Der Oberkörper bleibt aufrecht und lehnt nicht nach vorn."
    ),
    CLOUD_HANDS(
        id = "cloud_hands",
        title = "Wolkenhände (Yun Shou)",
        chineseSubtitle = "云手 · Ununterbrochener Wolkenfluss",
        cycleSeconds = 10.5f,
        inhaleCue = "Gewicht nach links verlagern, obere Hand zieht sanft vorbei",
        exhaleCue = "Gewicht nach rechts fließen lassen, Hände tauschen Höhe",
        postureTip = "Der Blick folgt ruhig der jeweils oberen Handfläche."
    ),
    GOLDEN_ROOSTER(
        id = "golden_rooster",
        title = "Goldener Hahn (Balance)",
        chineseSubtitle = "金鸡独立 · Ruhe auf einem Bein",
        cycleSeconds = 11.0f,
        inhaleCue = "Standbein tief verwurzeln & Knie mit der Hand sanft heben",
        exhaleCue = "Kontrolliert absenken & weich die Seite wechseln",
        postureTip = "Ein ruhiger Punkt in Augenhöhe schenkt sofort Stabilität."
    ),
    NECK_SHOULDER_FLOW(
        id = "neck_shoulder_flow",
        title = "Seidenhaspeln & Schultern",
        chineseSubtitle = "缠丝功 · Nacken & Gelenke lösen",
        cycleSeconds = 8.5f,
        inhaleCue = "Arme weich über die Seiten öffnen & Brustkorb weiten",
        exhaleCue = "Schultern tief fallen lassen & Nacken sanft entspannen",
        postureTip = "Jede Bewegung bleibt rund, klein und absolut schmerzfrei."
    );

    fun localizedTitle(language: AppLanguage): String = when (this) {
        WUJI_BREATH -> language.pick(title, "Στάση Γουτζί & συγκέντρωση Τσι", "Wuji Stance & Gathering Qi")
        OPENING_FORM -> language.pick(title, "Το Άνοιγμα (Ουρανός & Γη)", "The Opening (Heaven & Earth)")
        HOLD_THE_BALL -> language.pick(title, "Κράτημα μπάλας & χωρισμός χαίτης", "Hold the Ball & Parting Mane")
        WHITE_CRANE -> language.pick(title, "Ο Λευκός Γερανός", "White Crane Spreads Wings")
        BRUSH_KNEE_PUSH -> language.pick(title, "Βούρτσισμα γονάτου & ώθηση", "Brush Knee & Push")
        CLOUD_HANDS -> language.pick(title, "Χέρια σαν σύννεφα (Yun Shou)", "Cloud Hands (Yun Shou)")
        GOLDEN_ROOSTER -> language.pick(title, "Χρυσός Πετεινός (Ισορροπία)", "Golden Rooster (Balance)")
        NECK_SHOULDER_FLOW -> language.pick(title, "Ξετύλιγμα μεταξιού & ώμοι", "Silk Reeling & Shoulders")
    }

    fun localizedSubtitle(language: AppLanguage): String = when (this) {
        WUJI_BREATH -> language.pick(chineseSubtitle, "无极桩 · Γείωση & κοιλιακή αναπνοή", "无极桩 · Rooting & Belly Breathing")
        OPENING_FORM -> language.pick(chineseSubtitle, "起势 · Απαλή ανύψωση & κάθοδος", "起势 · Gentle Rising & Sinking")
        HOLD_THE_BALL -> language.pick(chineseSubtitle, "野马分鬃 · Συγκέντρωση & άνοιγμα ενέργειας", "野马分鬃 · Gathering & Parting Energy")
        WHITE_CRANE -> language.pick(chineseSubtitle, "白鹤亮翅 · Άνοιγμα φτερών & ισορροπία", "白鹤亮翅 · Spreading Wings & Balance")
        BRUSH_KNEE_PUSH -> language.pick(chineseSubtitle, "搂膝拗步 · Στάση τόξου & ρέουσα ώθηση", "搂膝拗步 · Bow Stance & Flowing Push")
        CLOUD_HANDS -> language.pick(chineseSubtitle, "云手 · Αδιάκοπη ροή νεφών", "云手 · Continuous Cloud Flow")
        GOLDEN_ROOSTER -> language.pick(chineseSubtitle, "金鸡独立 · Ηρεμία στο ένα πόδι", "金鸡独立 · Calm on One Leg")
        NECK_SHOULDER_FLOW -> language.pick(chineseSubtitle, "缠丝功 · Χαλάρωση αυχένα & αρθρώσεων", "缠丝功 · Releasing Neck & Joints")
    }

    fun localizedInhaleCue(language: AppLanguage): String = when (this) {
        WUJI_BREATH -> language.pick(inhaleCue, "Σήκωσε απαλά τα χέρια μπροστά στο Νταντιάν", "Raise hands softly in front of the Dantian")
        OPENING_FORM -> language.pick(inhaleCue, "Άφησε τα χέρια να αιωρηθούν αβίαστα στο ύψος των ώμων", "Let arms float effortlessly up to shoulder height")
        HOLD_THE_BALL -> language.pick(inhaleCue, "Μάζεψε το βάρος & σχημάτισε τη σφαίρα Τσι στο κέντρο", "Gather weight & shape the Qi ball at your center")
        WHITE_CRANE -> language.pick(inhaleCue, "Μετέφερε το βάρος πίσω & μάζεψε τα χέρια μπροστά στην καρδιά", "Shift weight back & gather arms before your heart")
        BRUSH_KNEE_PUSH -> language.pick(inhaleCue, "Μετέφερε το βάρος πίσω & ετοίμασε το χέρι δίπλα στο αυτί", "Shift weight back & prepare hand beside your ear")
        CLOUD_HANDS -> language.pick(inhaleCue, "Μετέφερε το βάρος αριστερά καθώς το πάνω χέρι περνά απαλά", "Shift weight left as the upper hand glides gently across")
        GOLDEN_ROOSTER -> language.pick(inhaleCue, "Ρίζωσε το πόδι στήριξης & σήκωσε απαλά το γόνατο με το χέρι", "Root standing leg & lift knee gently with the hand")
        NECK_SHOULDER_FLOW -> language.pick(inhaleCue, "Άνοιξε απαλά τα χέρια στο πλάι & διεύρυνε το στήθος", "Open arms softly to the sides & expand your chest")
    }

    fun localizedExhaleCue(language: AppLanguage): String = when (this) {
        WUJI_BREATH -> language.pick(exhaleCue, "Χαλάρωσε τους ώμους & βυθίσου απαλά στα γόνατα", "Soften shoulders & sink gently into your knees")
        OPENING_FORM -> language.pick(exhaleCue, "Άφησε πρώτα τους αγκώνες να κατέβουν, παλάμες προς τα κάτω", "Let elbows drop first, palms floating gently downward")
        HOLD_THE_BALL -> language.pick(exhaleCue, "Γλίστρησε απαλά προς τα έξω — ένα χέρι υψώνεται, ένα γειώνει", "Glide softly outward — one hand rises, one grounds")
        WHITE_CRANE -> language.pick(exhaleCue, "Σήκωσε το πάνω φτερό, το κάτω χέρι ήρεμα δίπλα στον γοφό", "Lift the upper wing, lower hand resting calmly by your hip")
        BRUSH_KNEE_PUSH -> language.pick(exhaleCue, "Ρέε προς τα εμπρός — βούρτσισε χαμηλά, ώθησε ήρεμα ψηλά", "Flow forward — brush low while pushing calmly forward")
        CLOUD_HANDS -> language.pick(exhaleCue, "Άφησε το βάρος να ρεύσει δεξιά, τα χέρια αλλάζουν ύψος", "Let weight flow right as hands smoothly exchange heights")
        GOLDEN_ROOSTER -> language.pick(exhaleCue, "Κατέβασε με έλεγχο & άλλαξε πλευρά απαλά", "Lower with control & transition softly to the other side")
        NECK_SHOULDER_FLOW -> language.pick(exhaleCue, "Άφησε τους ώμους να πέσουν χαμηλά & χαλάρωσε τον αυχένα", "Let shoulders drop low & gently release your neck")
    }

    fun localizedPostureTip(language: AppLanguage): String = when (this) {
        WUJI_BREATH -> language.pick(postureTip, "Τα γόνατα μένουν μαλακά, η κορυφή του κεφαλιού αιωρείται απαλά.", "Keep knees soft while the crown of your head floats upward.")
        OPENING_FORM -> language.pick(postureTip, "Οι καρποί μένουν χαλαροί σαν να στηρίζονται σε νερό.", "Keep wrists relaxed as if carried gently by water.")
        HOLD_THE_BALL -> language.pick(postureTip, "Η στροφή ξεκινά από τη μέση, όχι από τους ώμους.", "The turn originates from your waist, not your shoulders.")
        WHITE_CRANE -> language.pick(postureTip, "Το μπροστινό πέλμα ακουμπά πανάλαφρα στο μπροστινό μέρος.", "Your front foot rests feather-light on the ball of the foot.")
        BRUSH_KNEE_PUSH -> language.pick(postureTip, "Ο κορμός παραμένει όρθιος χωρίς να γέρνει μπροστά.", "Keep your torso upright without leaning forward.")
        CLOUD_HANDS -> language.pick(postureTip, "Το βλέμμα ακολουθεί ήρεμα την εκάστοτε πάνω παλάμη.", "Let your gaze softly follow whichever palm is on top.")
        GOLDEN_ROOSTER -> language.pick(postureTip, "Ένα ήρεμο σημείο στο ύψος των ματιών χαρίζει άμεση σταθερότητα.", "A calm focal point at eye level immediately steadies your balance.")
        NECK_SHOULDER_FLOW -> language.pick(postureTip, "Κάθε κίνηση μένει κυκλική, μικρή και απόλυτα ανώδυνη.", "Keep every movement circular, gentle, and completely pain-free.")
    }

    companion object {
        fun forLesson(dayNumber: Int, title: String = ""): TaiChiMovementAnimation {
            val lower = title.lowercase()
            return when {
                lower.contains("wolken") || lower.contains("yun shou") || lower.contains("cloud") || lower.contains("σύννεφ") -> CLOUD_HANDS
                lower.contains("kranich") || lower.contains("crane") || lower.contains("γεραν") -> WHITE_CRANE
                lower.contains("hahn") || lower.contains("fersentritt") || lower.contains("laute") || lower.contains("rooster") || lower.contains("lute") || lower.contains("πετειν") -> GOLDEN_ROOSTER
                lower.contains("knie") || lower.contains("peitsche") || lower.contains("affen") || lower.contains("faust") || lower.contains("knee") || lower.contains("whip") || lower.contains("γόνατ") -> BRUSH_KNEE_PUSH
                lower.contains("ball") || lower.contains("mähne") || lower.contains("spatz") || lower.contains("mane") || lower.contains("sparrow") || lower.contains("μπάλα") -> HOLD_THE_BALL
                lower.contains("nacken") || lower.contains("schulter") || lower.contains("seiden") || lower.contains("neck") || lower.contains("shoulder") || lower.contains("silk") || lower.contains("αυχέν") || lower.contains("ώμ") -> NECK_SHOULDER_FLOW
                lower.contains("öffnen") || lower.contains("himmel") || lower.contains("mond") || lower.contains("opening") || lower.contains("heaven") || lower.contains("moon") || lower.contains("άνοιγμα") -> OPENING_FORM
                lower.contains("wuji") || lower.contains("erdung") || lower.contains("grounding") || lower.contains("γουτζί") -> WUJI_BREATH
                else -> when (dayNumber) {
                    1, 24, 30 -> WUJI_BREATH
                    2, 3, 27, 29 -> OPENING_FORM
                    4, 5, 6, 11, 12, 13 -> HOLD_THE_BALL
                    7, 17, 21 -> WHITE_CRANE
                    8, 10, 14, 22, 23, 26 -> BRUSH_KNEE_PUSH
                    15, 16, 28 -> CLOUD_HANDS
                    9, 18, 19, 25 -> GOLDEN_ROOSTER
                    20 -> NECK_SHOULDER_FLOW
                    else -> WUJI_BREATH
                }
            }
        }
    }
}

private enum class MotionSpeed(val label: String, val multiplier: Float) {
    SLOW("0.6×", 0.6f),
    NORMAL("1.0×", 1.0f),
    FLOW("1.35×", 1.35f),
}

private data class ArticulatedPose(
    val head: Offset,
    val neck: Offset,
    val pelvis: Offset,
    val leftShoulder: Offset,
    val rightShoulder: Offset,
    val leftElbow: Offset,
    val rightElbow: Offset,
    val leftHand: Offset,
    val rightHand: Offset,
    val leftKnee: Offset,
    val rightKnee: Offset,
    val leftFoot: Offset,
    val rightFoot: Offset,
    val leftWeightFraction: Float, // 0f..1f
    val breathFraction: Float,     // 0f..1f (rising = inhale)
    val isInhale: Boolean,
    val showEnergyBall: Boolean = false,
)

/**
 * Computes normalized 2D coordinates in [-1..1] X and [0..1] Y (0 = top, 1 = ground)
 * strictly via periodic functions of phase (0f..1f) so looping is seamless.
 */
private fun computePose(
    movement: TaiChiMovementAnimation,
    rawPhase: Float,
): ArticulatedPose {
    val phase = ((rawPhase % 1f) + 1f) % 1f
    val theta = phase * 2f * PI.toFloat()
    val s = sin(theta)
    val c = cos(theta)
    val breath = (1f - c) * 0.5f // 0 -> 1 (0..0.5 inhale), 1 -> 0 (0.5..1 exhale)
    val isInhale = phase < 0.5f

    // Defaults (centered upright Wuji stance)
    var hipX = 0f
    var hipY = 0.56f
    var torsoLeanX = 0f
    var leftFootX = -0.17f
    var rightFootX = 0.17f
    var leftFootY = 0.89f
    var rightFootY = 0.89f
    var leftKneeX = -0.19f
    var rightKneeX = 0.19f
    var leftKneeY = 0.73f
    var rightKneeY = 0.73f
    var leftWeight = 0.5f
    var leftHand = Offset(-0.20f, 0.54f)
    var rightHand = Offset(0.20f, 0.54f)
    var elbowDrop = 0.055f
    var showEnergyBall = false

    when (movement) {
        TaiChiMovementAnimation.WUJI_BREATH -> {
            val kneeSink = 0.035f * (1f - breath)
            hipY = 0.55f + kneeSink
            leftKneeY = 0.72f + kneeSink * 0.6f
            rightKneeY = 0.72f + kneeSink * 0.6f
            val handY = 0.56f - 0.14f * breath
            val handSpread = 0.11f + 0.05f * breath
            leftHand = Offset(-handSpread, handY)
            rightHand = Offset(handSpread, handY)
            leftWeight = 0.5f
            showEnergyBall = true
        }

        TaiChiMovementAnimation.OPENING_FORM -> {
            val rise = breath
            hipY = 0.57f - 0.04f * rise
            leftKneeY = 0.73f - 0.02f * rise
            rightKneeY = 0.73f - 0.02f * rise
            val armY = 0.60f - 0.24f * rise
            val armSpread = 0.18f + 0.07f * sin(theta * 0.5f)
            leftHand = Offset(-armSpread, armY)
            rightHand = Offset(armSpread, armY)
            elbowDrop = 0.045f + 0.03f * (1f - rise)
            leftWeight = 0.5f
        }

        TaiChiMovementAnimation.HOLD_THE_BALL -> {
            hipX = 0.14f * s
            hipY = 0.58f + 0.025f * absFloat(s)
            leftFootX = -0.25f
            rightFootX = 0.25f
            leftKneeX = -0.23f + 0.06f * s
            rightKneeX = 0.23f + 0.06f * s
            leftKneeY = 0.74f
            rightKneeY = 0.74f
            leftWeight = (0.5f - 0.28f * s).coerceIn(0.18f, 0.82f)
            val part = absFloat(s)
            val dir = if (s >= 0f) 1f else -1f
            // At center (part ~ 0) hands hold the ball; at sides (part ~ 1) hands part diagonally
            leftHand = Offset(
                x = hipX - 0.10f - 0.20f * part * if (dir < 0f) 1.1f else 0.7f,
                y = 0.48f - 0.11f * s
            )
            rightHand = Offset(
                x = hipX + 0.10f + 0.20f * part * if (dir > 0f) 1.1f else 0.7f,
                y = 0.48f + 0.11f * s
            )
            showEnergyBall = part < 0.45f
        }

        TaiChiMovementAnimation.WHITE_CRANE -> {
            val expand = breath
            hipX = -0.10f * expand
            hipY = 0.57f + 0.015f * expand
            leftFootX = -0.18f
            rightFootX = 0.22f
            rightFootY = 0.89f - 0.025f * expand // light empty toe touch
            leftKneeX = -0.20f - 0.03f * expand
            rightKneeX = 0.17f
            leftKneeY = 0.73f
            rightKneeY = 0.74f - 0.02f * expand
            leftWeight = (0.55f + 0.30f * expand).coerceIn(0.2f, 0.88f)
            leftHand = Offset(
                x = hipX - 0.16f - 0.10f * expand,
                y = 0.50f + 0.11f * expand
            )
            rightHand = Offset(
                x = hipX + 0.14f + 0.15f * expand,
                y = 0.46f - 0.20f * expand
            )
            elbowDrop = 0.05f
        }

        TaiChiMovementAnimation.BRUSH_KNEE_PUSH -> {
            val shift = s // -1 left bow, +1 right bow
            hipX = 0.16f * shift
            hipY = 0.59f + 0.02f * absFloat(shift)
            torsoLeanX = 0.03f * shift
            leftFootX = -0.27f
            rightFootX = 0.27f
            leftKneeX = -0.26f + 0.06f * shift
            rightKneeX = 0.26f + 0.06f * shift
            leftKneeY = 0.74f
            rightKneeY = 0.74f
            leftWeight = (0.5f - 0.30f * shift).coerceIn(0.18f, 0.82f)
            // Pushing hand reaches forward/higher while brushing hand sweeps low across knee
            leftHand = Offset(
                x = hipX - 0.14f - 0.15f * (-shift).coerceAtLeast(0f) + 0.12f * shift.coerceAtLeast(0f),
                y = 0.47f + 0.15f * shift
            )
            rightHand = Offset(
                x = hipX + 0.14f + 0.15f * shift.coerceAtLeast(0f) - 0.12f * (-shift).coerceAtLeast(0f),
                y = 0.47f - 0.15f * shift
            )
        }

        TaiChiMovementAnimation.CLOUD_HANDS -> {
            hipX = 0.16f * s
            hipY = 0.58f
            leftFootX = -0.24f
            rightFootX = 0.24f
            leftKneeX = -0.23f + 0.06f * s
            rightKneeX = 0.23f + 0.06f * s
            leftKneeY = 0.74f
            rightKneeY = 0.74f
            leftWeight = (0.5f - 0.30f * s).coerceIn(0.18f, 0.82f)
            // Iconic counter-phased circular cloud ribbons
            leftHand = Offset(
                x = hipX + 0.24f * sin(theta),
                y = 0.43f - 0.12f * cos(theta)
            )
            rightHand = Offset(
                x = hipX + 0.24f * sin(theta + PI.toFloat()),
                y = 0.43f - 0.12f * cos(theta + PI.toFloat())
            )
            elbowDrop = 0.06f
        }

        TaiChiMovementAnimation.GOLDEN_ROOSTER -> {
            // Smoothly alternates lifting right leg (first half) and left leg (second half)
            val rightLift = sin(theta).coerceAtLeast(0f)
            val leftLift = (-sin(theta)).coerceAtLeast(0f)
            hipX = -0.10f * rightLift + 0.10f * leftLift
            hipY = 0.55f - 0.02f * (rightLift + leftLift)
            leftFootX = -0.15f
            rightFootX = 0.15f
            rightFootY = 0.89f - 0.17f * rightLift
            leftFootY = 0.89f - 0.17f * leftLift
            rightKneeX = 0.16f + 0.04f * rightLift
            leftKneeX = -0.16f - 0.04f * leftLift
            rightKneeY = 0.73f - 0.15f * rightLift
            leftKneeY = 0.73f - 0.15f * leftLift
            leftWeight = (0.5f + 0.46f * rightLift - 0.46f * leftLift).coerceIn(0.04f, 0.96f)
            rightHand = Offset(
                x = hipX + 0.17f,
                y = 0.50f - 0.22f * rightLift + 0.08f * leftLift
            )
            leftHand = Offset(
                x = hipX - 0.17f,
                y = 0.50f - 0.22f * leftLift + 0.08f * rightLift
            )
        }

        TaiChiMovementAnimation.NECK_SHOULDER_FLOW -> {
            val circleX = 0.14f * sin(theta)
            val circleY = 0.12f * (1f - cos(theta)) * 0.5f
            hipY = 0.56f + 0.02f * (1f - breath)
            torsoLeanX = 0.03f * sin(theta)
            leftWeight = (0.5f - 0.12f * sin(theta)).coerceIn(0.35f, 0.65f)
            leftHand = Offset(
                x = -0.22f - 0.12f * breath + circleX * 0.35f,
                y = 0.48f - circleY * 1.4f
            )
            rightHand = Offset(
                x = 0.22f + 0.12f * breath + circleX * 0.35f,
                y = 0.48f - circleY * 1.4f
            )
            elbowDrop = 0.055f
        }
    }

    val pelvis = Offset(hipX, hipY)
    val neck = Offset(hipX + torsoLeanX, hipY - 0.24f)
    val head = Offset(
        x = neck.x + if (movement == TaiChiMovementAnimation.NECK_SHOULDER_FLOW) 0.035f * s else 0f,
        y = neck.y - 0.085f
    )
    val leftShoulder = Offset(neck.x - 0.115f, neck.y + 0.025f)
    val rightShoulder = Offset(neck.x + 0.115f, neck.y + 0.025f)

    val leftElbow = computeSoftElbow(leftShoulder, leftHand, outwardSign = -1f, drop = elbowDrop)
    val rightElbow = computeSoftElbow(rightShoulder, rightHand, outwardSign = 1f, drop = elbowDrop)

    return ArticulatedPose(
        head = head,
        neck = neck,
        pelvis = pelvis,
        leftShoulder = leftShoulder,
        rightShoulder = rightShoulder,
        leftElbow = leftElbow,
        rightElbow = rightElbow,
        leftHand = leftHand,
        rightHand = rightHand,
        leftKnee = Offset(leftKneeX, leftKneeY),
        rightKnee = Offset(rightKneeX, rightKneeY),
        leftFoot = Offset(leftFootX, leftFootY),
        rightFoot = Offset(rightFootX, rightFootY),
        leftWeightFraction = leftWeight,
        breathFraction = breath,
        isInhale = isInhale,
        showEnergyBall = showEnergyBall,
    )
}

private fun computeSoftElbow(
    shoulder: Offset,
    hand: Offset,
    outwardSign: Float,
    drop: Float,
): Offset {
    val midX = (shoulder.x + hand.x) * 0.5f
    val midY = (shoulder.y + hand.y) * 0.5f
    val dx = hand.x - shoulder.x
    val dy = hand.y - shoulder.y
    val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(0.05f)
    val bend = (0.12f - dist * 0.16f).coerceIn(0.03f, 0.09f)
    return Offset(
        x = midX + outwardSign * bend,
        y = midY + drop
    )
}

private fun absFloat(value: Float): Float = if (value < 0f) -value else value

@Composable
fun TaiChiMotionVisualizerCard(
    initialMovement: TaiChiMovementAnimation,
    modifier: Modifier = Modifier,
    allowMovementSwitching: Boolean = false,
    onMovementChanged: ((TaiChiMovementAnimation) -> Unit)? = null,
    onOpenFocusDialog: ((TaiChiMovementAnimation) -> Unit)? = null,
) {
    val lang = LocalAppLanguage.current
    var selectedMovement by remember(initialMovement) { mutableStateOf(initialMovement) }
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableStateOf(MotionSpeed.NORMAL) }
    var phase by remember(selectedMovement) { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, selectedMovement, speed) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (isPlaying) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
                    val deltaPhase = (deltaSec * speed.multiplier) / selectedMovement.cycleSeconds
                    phase = (phase + deltaPhase) % 1f
                }
                lastNanos = frameNanos
            }
        }
    }

    val currentPose = remember(selectedMovement, phase) { computePose(selectedMovement, phase) }
    val leftPercent = (currentPose.leftWeightFraction * 100f).toInt().coerceIn(5, 95)
    val rightPercent = 100 - leftPercent

    val breathBadgeColor by animateColorAsState(
        targetValue = if (currentPose.isInhale) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.tertiaryContainer
        },
        label = "motion_breath_badge_color"
    )
    val breathTextColor by animateColorAsState(
        targetValue = if (currentPose.isInhale) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onTertiaryContainer
        },
        label = "motion_breath_text_color"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tai_chi_motion_visualizer_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SelfImprovement,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Column {
                        Text(
                            text = tr("Bewegungs-Visualisierung", "Οπτικοποίηση κίνησης", "Movement Visualizer"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = selectedMovement.localizedTitle(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = selectedMovement.localizedSubtitle(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (onOpenFocusDialog != null) {
                    IconButton(
                        onClick = { onOpenFocusDialog(selectedMovement) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("motion_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Fullscreen,
                            contentDescription = tr(
                                de = "Bewegungs-Animation im Vollbild öffnen",
                                el = "Άνοιγμα κίνησης σε πλήρη οθόνη",
                                en = "Open movement animation fullscreen",
                            ),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Optional Movement Selector Chips (e.g., on Home Screen Studio)
            if (allowMovementSwitching) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(TaiChiMovementAnimation.entries, key = { it.id }) { movement ->
                        FilterChip(
                            selected = movement == selectedMovement,
                            onClick = {
                                selectedMovement = movement
                                phase = 0f
                                onMovementChanged?.invoke(movement)
                            },
                            label = { Text(movement.localizedTitle(lang)) },
                            modifier = Modifier.testTag("motion_chip_${movement.id}")
                        )
                    }
                }
            }

            // Animated Zen Canvas Stage
            TaiChiMotionCanvasStage(
                movement = selectedMovement,
                phase = phase,
                pose = currentPose,
                heightDp = 240
            )

            // Live Breath & Movement Cue Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = breathBadgeColor.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, breathTextColor.copy(alpha = 0.22f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = breathTextColor,
                        modifier = Modifier.size(10.dp)
                    ) {}
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentPose.isInhale) {
                                tr("Einatmen", "Εισπνοή", "Inhale")
                            } else {
                                tr("Ausatmen", "Εκπνοή", "Exhale")
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = breathTextColor
                        )
                        Text(
                            text = if (currentPose.isInhale) {
                                selectedMovement.localizedInhaleCue(lang)
                            } else {
                                selectedMovement.localizedExhaleCue(lang)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Live Yin-Yang Weight Distribution Indicator
            WeightBalanceIndicator(
                leftPercent = leftPercent,
                rightPercent = rightPercent
            )

            // Playback & Tempo Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("motion_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) {
                            tr("Animation pausieren", "Παύση κίνησης", "Pause animation")
                        } else {
                            tr("Animation abspielen", "Αναπαραγωγή κίνησης", "Play animation")
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isPlaying) tr("Pause", "Παύση", "Pause") else tr("Abspielen", "Αναπαραγωγή", "Play"))
                }

                IconButton(
                    onClick = { phase = 0f },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("motion_restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Replay,
                        contentDescription = tr("Bewegung von vorn starten", "Επανεκκίνηση κίνησης", "Restart movement"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Tempo pill selector
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Speed,
                            contentDescription = tr("Tempo", "Ρυθμός", "Speed"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(start = 6.dp, end = 4.dp)
                                .size(16.dp)
                        )
                        MotionSpeed.entries.forEach { option ->
                            val selected = option == speed
                            Surface(
                                onClick = { speed = option },
                                shape = MaterialTheme.shapes.extraSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("motion_speed_${option.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = lang.pick(
                    de = "Haltungs-Hinweis: ${selectedMovement.localizedPostureTip(lang)}",
                    el = "Συμβουλή στάσης: ${selectedMovement.localizedPostureTip(lang)}",
                    en = "Posture tip: ${selectedMovement.localizedPostureTip(lang)}",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TaiChiMotionFocusDialog(
    initialMovement: TaiChiMovementAnimation,
    onDismiss: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    var selectedMovement by remember(initialMovement) { mutableStateOf(initialMovement) }
    var isPlaying by remember { mutableStateOf(true) }
    var speed by remember { mutableStateOf(MotionSpeed.SLOW) }
    var phase by remember(selectedMovement) { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying, selectedMovement, speed) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (isPlaying) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
                    val deltaPhase = (deltaSec * speed.multiplier) / selectedMovement.cycleSeconds
                    phase = (phase + deltaPhase) % 1f
                }
                lastNanos = frameNanos
            }
        }
    }

    val currentPose = remember(selectedMovement, phase) { computePose(selectedMovement, phase) }
    val leftPercent = (currentPose.leftWeightFraction * 100f).toInt().coerceIn(5, 95)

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
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .widthIn(max = 600.dp)
                .testTag("tai_chi_motion_focus_dialog"),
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
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("Fokus-Ansicht · Bewegungsfluss", "Προβολή εστίασης · Ροή κίνησης", "Focus View · Movement Flow"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = selectedMovement.localizedTitle(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("motion_focus_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = tr("Vollbild schließen", "Κλείσιμο πλήρους οθόνης", "Close fullscreen")
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(TaiChiMovementAnimation.entries, key = { it.id }) { movement ->
                        FilterChip(
                            selected = movement == selectedMovement,
                            onClick = {
                                selectedMovement = movement
                                phase = 0f
                            },
                            label = { Text(movement.localizedTitle(lang)) }
                        )
                    }
                }

                TaiChiMotionCanvasStage(
                    movement = selectedMovement,
                    phase = phase,
                    pose = currentPose,
                    heightDp = 310
                )

                Text(
                    text = if (currentPose.isInhale) {
                        "${tr("Einatmen", "Εισπνοή", "Inhale")} · ${selectedMovement.localizedInhaleCue(lang)}"
                    } else {
                        "${tr("Ausatmen", "Εκπνοή", "Exhale")} · ${selectedMovement.localizedExhaleCue(lang)}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                WeightBalanceIndicator(
                    leftPercent = leftPercent,
                    rightPercent = 100 - leftPercent
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isPlaying) tr("Pause", "Παύση", "Pause") else tr("Abspielen", "Αναπαραγωγή", "Play"))
                    }
                    OutlinedButton(
                        onClick = {
                            speed = when (speed) {
                                MotionSpeed.SLOW -> MotionSpeed.NORMAL
                                MotionSpeed.NORMAL -> MotionSpeed.FLOW
                                MotionSpeed.FLOW -> MotionSpeed.SLOW
                            }
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("${tr("Tempo", "Ρυθμός", "Speed")} ${speed.label}")
                    }
                }
            }
        }
    }
}

@Composable
private fun WeightBalanceIndicator(
    leftPercent: Int,
    rightPercent: Int,
) {
    val lang = LocalAppLanguage.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = lang.pick("Links $leftPercent%", "Αριστερά $leftPercent%", "Left $leftPercent%"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = tr("Gewichtsfluss (Yin / Yang)", "Ροή βάρους (Γιν / Γιανγκ)", "Weight Flow (Yin / Yang)"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = lang.pick("Rechts $rightPercent%", "Δεξιά $rightPercent%", "Right $rightPercent%"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Box(
                modifier = Modifier
                    .weight((leftPercent / 100f).coerceIn(0.05f, 0.95f))
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary)
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            )
            Box(
                modifier = Modifier
                    .weight((rightPercent / 100f).coerceIn(0.05f, 0.95f))
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.78f))
            )
        }
    }
}

@Composable
private fun TaiChiMotionCanvasStage(
    movement: TaiChiMovementAnimation,
    phase: Float,
    pose: ArticulatedPose,
    heightDp: Int,
) {
    val lang = LocalAppLanguage.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val inkColor = MaterialTheme.colorScheme.onSurface
    val stageTop = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
    val stageBottom = MaterialTheme.colorScheme.surfaceContainer
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    val trailPoses = remember(movement, phase) {
        List(14) { idx ->
            val offsetPhase = phase - (idx * 0.015f)
            computePose(movement, offsetPhase)
        }
    }
    val canvasDesc = lang.pick(
        de = "Animierte Tai-Chi-Bewegung: ${movement.localizedTitle(lang)}",
        el = "Κινούμενη απεικόνιση Τάι Τσι: ${movement.localizedTitle(lang)}",
        en = "Animated Tai Chi movement: ${movement.localizedTitle(lang)}",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(
                Brush.verticalGradient(
                    colors = listOf(stageTop, stageBottom)
                )
            )
            .semantics {
                contentDescription = canvasDesc
            }
            .testTag("tai_chi_motion_canvas")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val scale = minOf(w * 0.92f, h * 0.98f)
            val originX = w * 0.5f
            val originY = h * 0.04f

            fun mapPt(pt: Offset): Offset = Offset(
                x = originX + pt.x * scale,
                y = originY + pt.y * scale
            )

            // 1. Subtle Zen Breathing Halo behind practitioner
            val haloCenter = mapPt(Offset(pose.pelvis.x, 0.44f))
            val haloRadius = scale * (0.28f + 0.07f * pose.breathFraction)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.16f + 0.08f * pose.breathFraction),
                        Color.Transparent
                    ),
                    center = haloCenter,
                    radius = haloRadius
                ),
                radius = haloRadius,
                center = haloCenter
            )

            // 2. Ground mat ellipse & foot rooting rings
            val groundY = originY + 0.90f * scale
            drawOval(
                color = outlineColor.copy(alpha = 0.30f),
                topLeft = Offset(originX - scale * 0.42f, groundY - scale * 0.032f),
                size = Size(scale * 0.84f, scale * 0.068f)
            )

            val leftFootPx = mapPt(pose.leftFoot)
            val rightFootPx = mapPt(pose.rightFoot)
            drawCircle(
                color = primaryColor.copy(alpha = 0.14f + 0.30f * pose.leftWeightFraction),
                radius = scale * (0.035f + 0.032f * pose.leftWeightFraction),
                center = Offset(leftFootPx.x, groundY)
            )
            drawCircle(
                color = tertiaryColor.copy(alpha = 0.14f + 0.30f * (1f - pose.leftWeightFraction)),
                radius = scale * (0.035f + 0.032f * (1f - pose.leftWeightFraction)),
                center = Offset(rightFootPx.x, groundY)
            )

            // 3. Flowing Qi Silk Ribbons trailing both hands
            drawQiTrail(
                points = trailPoses.map { mapPt(it.leftHand) },
                color = primaryColor,
                baseStrokePx = 5.dp.toPx()
            )
            drawQiTrail(
                points = trailPoses.map { mapPt(it.rightHand) },
                color = tertiaryColor,
                baseStrokePx = 5.dp.toPx()
            )

            // 4. Optional glowing Qi Energy Ball between hands
            if (pose.showEnergyBall) {
                val lh = mapPt(pose.leftHand)
                val rh = mapPt(pose.rightHand)
                val ballCenter = Offset((lh.x + rh.x) * 0.5f, (lh.y + rh.y) * 0.5f)
                val ballRadius = (scale * 0.075f) * (0.85f + 0.25f * pose.breathFraction)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.42f),
                            secondaryColor.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = ballCenter,
                        radius = ballRadius * 1.45f
                    ),
                    radius = ballRadius * 1.45f,
                    center = ballCenter
                )
            }

            // 5. Articulated Calligraphic Practitioner Silhouette
            val headPx = mapPt(pose.head)
            val neckPx = mapPt(pose.neck)
            val pelvisPx = mapPt(pose.pelvis)
            val lShoulderPx = mapPt(pose.leftShoulder)
            val rShoulderPx = mapPt(pose.rightShoulder)
            val lElbowPx = mapPt(pose.leftElbow)
            val rElbowPx = mapPt(pose.rightElbow)
            val lHandPx = mapPt(pose.leftHand)
            val rHandPx = mapPt(pose.rightHand)
            val lKneePx = mapPt(pose.leftKnee)
            val rKneePx = mapPt(pose.rightKnee)

            val limbStroke = 7.dp.toPx()
            val legStroke = 8.5.dp.toPx()

            // Legs
            drawSmoothLimb(pelvisPx, lKneePx, leftFootPx, inkColor.copy(alpha = 0.85f), legStroke)
            drawSmoothLimb(pelvisPx, rKneePx, rightFootPx, inkColor.copy(alpha = 0.85f), legStroke)

            // Feet pads
            drawLine(
                color = inkColor,
                start = Offset(leftFootPx.x - 9.dp.toPx(), leftFootPx.y),
                end = Offset(leftFootPx.x + 6.dp.toPx(), leftFootPx.y),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = inkColor,
                start = Offset(rightFootPx.x - 6.dp.toPx(), rightFootPx.y),
                end = Offset(rightFootPx.x + 9.dp.toPx(), rightFootPx.y),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Tunic / Torso soft organic shape
            val torsoPath = Path().apply {
                moveTo(lShoulderPx.x, lShoulderPx.y)
                lineTo(rShoulderPx.x, rShoulderPx.y)
                lineTo(pelvisPx.x + scale * 0.085f, pelvisPx.y + scale * 0.02f)
                lineTo(pelvisPx.x - scale * 0.085f, pelvisPx.y + scale * 0.02f)
                close()
            }
            drawPath(
                path = torsoPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.88f),
                        primaryColor.copy(alpha = 0.65f)
                    ),
                    startY = lShoulderPx.y,
                    endY = pelvisPx.y
                )
            )
            drawPath(
                path = torsoPath,
                color = inkColor.copy(alpha = 0.25f),
                style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
            )

            // Glowing Dantian core at lower belly
            val dantianCenter = Offset(pelvisPx.x, pelvisPx.y - scale * 0.045f)
            drawCircle(
                color = tertiaryColor.copy(alpha = 0.55f + 0.35f * pose.breathFraction),
                radius = 5.dp.toPx() + 2.5.dp.toPx() * pose.breathFraction,
                center = dantianCenter
            )

            // Head & Neck
            drawLine(
                color = inkColor.copy(alpha = 0.88f),
                start = neckPx,
                end = headPx,
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = inkColor.copy(alpha = 0.90f),
                radius = scale * 0.056f,
                center = headPx
            )

            // Flowing Arms
            drawSmoothLimb(lShoulderPx, lElbowPx, lHandPx, inkColor.copy(alpha = 0.90f), limbStroke)
            drawSmoothLimb(rShoulderPx, rElbowPx, rHandPx, inkColor.copy(alpha = 0.90f), limbStroke)

            // Luminous Palms (left = Jade, right = Terracotta accent for instant left/right clarity)
            drawCircle(
                color = primaryColor,
                radius = 6.5.dp.toPx(),
                center = lHandPx
            )
            drawCircle(
                color = tertiaryColor,
                radius = 6.5.dp.toPx(),
                center = rHandPx
            )
        }
    }
}

private fun DrawScope.drawSmoothLimb(
    start: Offset,
    joint: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float,
) {
    val path = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(joint.x, joint.y, end.x, end.y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawQiTrail(
    points: List<Offset>,
    color: Color,
    baseStrokePx: Float,
) {
    if (points.size < 2) return
    val lastIndex = points.lastIndex.toFloat()
    for (i in 0 until points.lastIndex) {
        val t = 1f - (i / lastIndex)
        drawLine(
            color = color.copy(alpha = 0.38f * t * t),
            start = points[i],
            end = points[i + 1],
            strokeWidth = baseStrokePx * (0.25f + 0.75f * t),
            cap = StrokeCap.Round
        )
    }
}
